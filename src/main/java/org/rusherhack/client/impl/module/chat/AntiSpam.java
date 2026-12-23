package org.rusherhack.client.impl.module.chat;
import org.rusherhack.client.impl.util.AntiSpamMessageEntry;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GuiMessage;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.rusherhack.client.CryptoUtils;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.gui.IMixinChatComponent;
import org.rusherhack.client.api.config.TextConfiguration;
import org.rusherhack.client.api.events.client.chat.EventAddChat;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.objects.PlayerMessage;
import org.rusherhack.client.api.utils.objects.PlayerMessage$Whisper;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class AntiSpam extends ToggleableModule {
   private final BooleanSetting exclusions = new BooleanSetting("Exclusions", true);
   private final BooleanSetting words = new BooleanSetting("Words", true);
   private final BooleanSetting booleanSetting;
   private final EnumSetting<AntiSpamMode> mode = new EnumSetting<>("Mode", AntiSpamMode.HIDE);
   private final BooleanSetting combine = new BooleanSetting("Combine", true);
   private final NumberSetting<Long> time = new NumberSetting<>("Time", 10L, 1L, 60L);
   private final TextConfiguration regexBlacklistConfig;
   private final TextConfiguration wordBlacklistConfig;
   private final BooleanSetting blacklist = new BooleanSetting("Blacklist", false);
   private final HashMap<String, Integer> hashMap;
   private final TextConfiguration exclusionsConfig;
   private final StringSetting command = new StringSetting("Command", "ignore").setVisibility(() -> this.mode.getValue().equals(AntiSpamMode.IGNORE));
   private final BooleanSetting friends = new BooleanSetting("Friends", true);
   private final AntiSpamMessageEntry wordBlacklist;
   private final AntiSpamMessageEntry exclusionsList;
   private final NumberSetting<Integer> messages;
   private final NumberSetting<Integer> depth;
   private final BooleanSetting whispers = new BooleanSetting("Whispers", true);
   private final BooleanSetting frequency = new BooleanSetting("Frequency", false);
   private final AntiSpamMessageEntry regexBlacklist;
   private final BooleanSetting regex = new BooleanSetting("Regex", true);

   private void syncConfigs(boolean flag) {
      if (flag) {
         this.exclusionsConfig.write(this.exclusionsList);
         this.wordBlacklistConfig.write(this.wordBlacklist);
         this.regexBlacklistConfig.write(this.regexBlacklist);
      }

      this.exclusionsConfig.read(this.exclusionsList);
      this.wordBlacklistConfig.read(this.wordBlacklist);
      this.regexBlacklistConfig.read(this.regexBlacklist);
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   @Override
   public void onEnable() {
      this.syncConfigs(false);
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      AntiSpam antiSpam = null;
      boolean flag = false;
      String str = null;
      Object obj = null;
      Packet packet;
      Component component;
      if ((packet = receive.getPacket()) instanceof ClientboundSystemChatPacket) {
         ClientboundSystemChatPacket packet2;
         component = (packet2 = (ClientboundSystemChatPacket)packet).content();
      } else {
         Packet packet3;
         if ((packet3 = receive.getPacket()) instanceof ClientboundPlayerChatPacket) {
            ClientboundPlayerChatPacket packet4;
            Component component2;
            if ((component2 = (packet4 = (ClientboundPlayerChatPacket)packet3).unsignedContent()) == null) {
               return;
            }

            component = component2;
         } else {
            Packet packet5;
            if (!((packet5 = receive.getPacket()) instanceof ClientboundDisguisedChatPacket)) {
               return;
            }

            component = ((ClientboundDisguisedChatPacket)packet5).message();
         }
      }

      String str2 = ChatUtils.stripFormatting(component.getString());
      PlayerMessage playerMessage;
      PlayerMessage playerMessage2;
      if ((playerMessage = PlayerMessage.parse(str2, true)) instanceof PlayerMessage$Whisper) {
         PlayerMessage$Whisper whisper = (PlayerMessage$Whisper)playerMessage;
         String str3 = whisper.getSender();
         String text = whisper.getMessage();
         String str4 = whisper.getRecipient();
         this.debug("whisper: " + str3 + " -> " + str4 + ": " + text);
         playerMessage2 = playerMessage;
      } else {
         this.debug("message: " + playerMessage.getSender() + ": " + playerMessage.getMessage());
         playerMessage2 = playerMessage;
      }

      String text2 = playerMessage2.getMessage();
      if (!(playerMessage instanceof PlayerMessage$Whisper) || (Boolean)this.whispers.getValue()) {
         String str5;
         if ((str5 = playerMessage.getSender()) != null) {
            if (str5.equalsIgnoreCase(Globals.mc.player.getName().getString()) && !(Boolean)this.booleanSetting.getValue()) {
               return;
            }

            if ((Boolean)this.exclusions.getValue()) {
               if ((Boolean)this.friends.getValue() && RusherHackAPI.getRelationManager().isFriend(str5)) {
                  return;
               }

               for (String str6 : this.exclusionsList.getNonBlankLines()) {
                  if (str5.equalsIgnoreCase(str6)) {
                     return;
                  }
               }
            }
         }

         boolean flag2 = false;
         if (str5 != null && (Boolean)this.frequency.getValue()) {
            HashMap map = this.hashMap;
            int n = this.hashMap.getOrDefault(str5, 0);
            map.put(str5, n + 1);
            if (this.hashMap.get(str5) > this.messages.getValue()) {
               this.debug("message failed frequency check");
               flag2 = true;
            }

            CryptoUtils.scheduledThreadPoolExecutor.schedule(() -> {
               this.debug("lowered frequency");
               this.hashMap.computeIfPresent(str5, (a, b) -> {
                  Integer n2 = b;
                  int n3 = n2;
                  return Math.max(n3 - 1, 0);
               });
            }, this.time.getValue(), TimeUnit.SECONDS);
         }

         label132: {
            if (!flag2 && (Boolean)this.blacklist.getValue()) {
               label128: {
                  if ((Boolean)this.words.getValue()) {
                     List list = this.wordBlacklist.getNonBlankLines().stream().map(String::toLowerCase).toList();
                     String[] strings;
                     int n4 = (strings = text2.split(" ")).length;

                     for (int i = 0; i < n4; i++) {
                        String str7 = strings[i];
                        if (list.contains(str7.toLowerCase())) {
                           antiSpam = this;
                           this.debug("message failed word blacklist check");
                           flag2 = true;
                           break label128;
                        }
                     }
                  }

                  antiSpam = this;
               }

               if ((Boolean)this.regex.getValue()) {
                  Iterator it = this.regexBlacklist.getNonBlankLines().iterator();

                  label116:
                  while (true) {
                     Iterator it2 = it;

                     while (true) {
                        flag = it2.hasNext();

                        while (true) {
                           if (!flag) {
                              break label116;
                           }

                           String str8 = (String)it.next();

                           Pattern pattern;
                           try {
                              pattern = Pattern.compile(str8);
                           } catch (Exception e) {
                              this.debug("invalid regex pattern: " + str8);
                              String str9 = "Invalid regex pattern: " + str8;
                              this.logger.error(str9, new Object[]{e});
                              it2 = it;
                              break;
                           }

                           if (!pattern.matcher(text2).find()) {
                              continue label116;
                           }

                           flag = true;
                           this.debug("message failed regex blacklist check");
                           flag2 = true;
                           if (obj == null) {
                              break label132;
                           }
                        }
                     }
                  }
               }
            }

            flag = flag2;
         }

         label98: {
            if (flag) {
               if (this.mode.getValue().equals(AntiSpamMode.IGNORE)) {
                  str = str5;
                  if (obj != null) {
                     break label98;
                  }

                  if (str5 != null) {
                     Object[] args = new Object[]{this.command.getValue(), null};
                     args[1] = str5;
                     str = String.format("%s %s", args);
                     break label98;
                  }
               }

               receive.setCancelled(true);
            }

            return;
         }

         String str10 = str;
         Globals.mc.player.connection.sendCommand(str10);
      }
   }

   @Subscribe
   private void onAddChat(EventAddChat event) {
      String str = null;
      Object obj = null;
      if ((Boolean)this.combine.getValue()) {
         Component component;
         String str2 = ChatUtils.stripFormatting((component = event.getChatComponent()).getString().toLowerCase());
         IMixinChatComponent chatComponent;
         List list = (chatComponent = (IMixinChatComponent)Globals.mc.gui.getChat()).getAllMessages();

         for (int i = 0; i < list.size() && i < this.depth.getValue(); i++) {
            int n;
            label77: {
               String str3;
               label86: {
                  Component component2 = ((GuiMessage)list.get(i)).content();
                  List list2 = component2.getSiblings();
                  str3 = ChatUtils.stripFormatting(component2.getString().toLowerCase());
                  n = 1;
                  Object obj2 = list2;
                  if (obj == null) {
                     if (list2.isEmpty()) {
                        break label86;
                     }

                     int size = list2.size();
                     obj2 = list2.get(size - 1);
                  }

                  String str4;
                  String str5 = str4 = ChatUtils.stripFormatting(((Component)obj2).getString().toLowerCase());
                  if (obj == null) {
                     if (str5 == null) {
                        break label86;
                     }

                     str5 = str4;
                  }

                  byte b = (byte)(str5.startsWith(" [x") ? 1 : 0);
                  if (obj == null) {
                     if (b == 0) {
                        break label86;
                     }

                     b = (byte)(str4.endsWith("]") ? 1 : 0);
                  }

                  if (obj == null) {
                     if (b == 0) {
                        break label86;
                     }

                     try {
                        int n2 = str4.length();
                        n = Integer.parseInt(str4.substring(3, n2 - 1));
                        b = 0;
                     } catch (NumberFormatException e) {
                        String str6 = "Failed to parse counter: " + str4;
                        this.logger.error(str6, new Object[]{e});
                        break label86;
                     }
                  }

                  String str7;
                  try {
                     str7 = str3.substring(b, str3.length() - str4.length());
                  } catch (NumberFormatException e2) {
                     String str8 = "Failed to parse counter: " + str4;
                     this.logger.error(str8, new Object[]{e2});
                     break label86;
                  }

                  str = str7;
                  break label77;
               }

               str = str3;
            }

            if (str.equalsIgnoreCase(str2) || obj != null) {
               n++;
               MutableComponent component3;
               (component3 = MutableComponent.create(component.getContents())).setStyle(component.getStyle());
               Iterator it = component.getSiblings().iterator();
               Iterator it2 = it;

               while (true) {
                  if (!it2.hasNext()) {
                     Object[] args = new Object[]{ChatFormatting.GRAY, null};
                     args[1] = n;
                     component3.append(String.format(" %s[x%s]", args));
                     event.setChatComponent(component3);
                     list.remove(i);
                     RusherHackAPI.schedule(chatComponent::invokeRefreshTrimmedMessage);
                     break;
                  }

                  Component component4 = (Component)it.next();
                  if (obj != null) {
                     break;
                  }

                  it2 = it;
                  component3.append(component4);
               }

               return;
            }
         }

         return;
      }
   }

   private void debug(String str) {
      if ((Boolean)this.booleanSetting.getValue()) {
         ChatUtils.print(str);
      }
   }

   public AntiSpam() {
      super("AntiSpam", "Remove spam from chat", ModuleCategory.CHAT);
      BooleanSetting setting = new BooleanSetting("Debug", false);
      this.booleanSetting = setting.setHidden(true);
      Integer n = 50;
      this.depth = new NumberSetting<>("Depth", n, 1, 100);
      Integer n2 = 5;
      this.messages = new NumberSetting<>("Messages", n2, 1, 20);
      this.hashMap = new HashMap<>();
      this.exclusionsList = new AntiSpamMessageEntry();
      this.wordBlacklist = new AntiSpamMessageEntry();
      this.regexBlacklist = new AntiSpamMessageEntry();
      this.exclusionsConfig = TextConfiguration.createConfiguration("antispam", "exclusions").allowNewLines();
      this.wordBlacklistConfig = TextConfiguration.createConfiguration("antispam", "wordblacklist").allowNewLines();
      this.regexBlacklistConfig = TextConfiguration.createConfiguration("antispam", "regexblacklist").allowNewLines();
      this.exclusions.addSubSettings(new Setting[]{this.friends});
      this.frequency.addSubSettings(this.messages, this.time);
      this.blacklist.addSubSettings(this.words, this.regex);
      this.combine.addSubSettings(new Setting[]{this.depth});
      this.registerSettings(this.mode, this.booleanSetting, this.command, this.exclusions, this.whispers, this.combine, this.frequency, this.blacklist);
      List list = this.exclusionsList.stringList;
      String[] strings = new String[]{"John200410", null, null, null};
      strings[1] = "RusherB0T";
      strings[2] = "LolRiTTeRBot";
      strings[3] = "ux1";
      list.addAll(Arrays.asList(strings));
      boolean flag = !(this.exclusionsConfig.getFile().exists() && this.wordBlacklistConfig.getFile().exists() && this.regexBlacklistConfig.getFile().exists());

      this.syncConfigs(flag);
   }
}
