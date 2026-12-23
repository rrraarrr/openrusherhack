package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.impl.setting.RichPresenceButtonField;
import org.rusherhack.client.impl.setting.RichPresenceDetailsField;
import org.rusherhack.client.impl.setting.RichPresenceFieldBase;
import org.rusherhack.client.impl.setting.RichPresenceLargeImageField;
import org.rusherhack.client.impl.setting.RichPresenceLargeTextField;
import org.rusherhack.client.impl.setting.RichPresencePartyField;
import org.rusherhack.client.impl.setting.RichPresenceSmallImageField;
import org.rusherhack.client.impl.setting.RichPresenceSmallTextField;
import org.rusherhack.client.impl.setting.RichPresenceStateField;
import org.rusherhack.client.impl.util.RichPresenceIpcListener;
import org.rusherhack.client.impl.hud.QueueHud;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.entities.DiscordBuild;
import com.jagrosh.discordipc.entities.RichPresence.Builder;
import com.jagrosh.discordipc.entities.pipe.PipeStatus;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.rusherhack.client.CryptoUtils;
import org.rusherhack.client.BuildInfo;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.internal.EventRusherHack$Unload;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;
import org.rusherhack.core.utils.Timer;

public final class RichPresence extends ToggleableModule {
   private final Timer timer = new Timer();
   private int partyMax;
   private final StringSetting state3;
   private final StringSetting globalDetails = new StringSetting("GlobalDetails", "");
   private final RichPresenceFieldBase richPresenceFieldBase;
   private final List<RichPresenceFieldBase> fields;
   private final BooleanSetting queue = new BooleanSetting("Queue", true);
   private final NullSetting mainMenu = new NullSetting("Main Menu");
   private final NullSetting inGame = new NullSetting("In Game");
   private final StringSetting details = new StringSetting("Details", "Main Menu").setNameVisible(false);
   private final RichPresenceFieldBase richPresenceFieldBase2;
   private final EnumSetting<RichPresenceMode> mode = new EnumSetting<>("Mode", RichPresenceMode.BASIC);
   private final NumberSetting<Long> delay = new NumberSetting<>("Delay", 2000L, 200L, 10000L);
   public int queuePosition;
   private final NullSetting basicCustomization = new NullSetting("Basic Customization").setVisibility(() -> this.mode.getValue().equals(RichPresenceMode.BASIC));
   private final NullSetting advanced = new NullSetting("Advanced").setVisibility(() -> this.mode.getValue().equals(RichPresenceMode.ADVANCED));
   public int queueLength;
   private static final IPCClient IPC_CLIENT = new IPCClient(Long.parseLong("640331600118153232"));
   private final StringSetting imageURL = new StringSetting("ImageURL", "");
   private final NullSetting inQueue;
   private final RichPresenceFieldBase richPresenceFieldBase3;
   private int partySize;
   private final RichPresenceFieldBase richPresenceFieldBase4;
   private final StringSetting globalState = new StringSetting("GlobalState", "");
   private final StringSetting details2 = new StringSetting("Details", "Playing %server-ip%").setNameVisible(false);
   private final RichPresenceFieldBase richPresenceFieldBase5;
   public static final Builder builder = new Builder();
   private long startTimestamp;
   private final Timer timer2 = new Timer();
   private final BooleanSetting serverIP = new BooleanSetting("ServerIP", false);
   private final RichPresenceFieldBase richPresenceFieldBase6;
   private final StringSetting state2;
   private final RichPresenceFieldBase richPresenceFieldBase7;
   private final BooleanSetting priority = new BooleanSetting("Priority", false);
   private final StringSetting state = new StringSetting("State", "In queue").setNameVisible(false);
   private final BooleanSetting globals = new BooleanSetting("Globals", false);
   private final StringSetting details3 = new StringSetting("Details", "Playing %server-ip%").setNameVisible(false);
   private final RichPresenceFieldBase richPresenceFieldBase8;

   public RichPresence() {
      super("RichPresence", "Adds Discord Rich Presence", ModuleCategory.CLIENT);
      this.state2 = new StringSetting("State", "https://rusherhack.org/").setNameVisible(false);
      this.inQueue = new NullSetting("In Queue").setVisibility(this.queue::getValue);
      this.state3 = new StringSetting("State", "https://rusherhack.org/").setNameVisible(false);
      this.queuePosition = -1;
      this.queueLength = -1;
      this.partyMax = 1;
      this.partySize = 1;
      this.startTimestamp = System.currentTimeMillis();
      this.fields = new ArrayList<>();
      this.richPresenceFieldBase7 = new RichPresenceSmallTextField(this, "server-ip");
      this.richPresenceFieldBase = new RichPresenceSmallImageField(this, "dimension");
      this.richPresenceFieldBase8 = new RichPresencePartyField(this, "queue-position");
      this.richPresenceFieldBase5 = new RichPresenceLargeTextField(this, "queue-length");
      this.richPresenceFieldBase4 = new RichPresenceLargeImageField(this, "username");
      this.richPresenceFieldBase2 = new RichPresenceButtonField(this, "health");
      this.richPresenceFieldBase6 = new RichPresenceDetailsField(this, "hunger");
      this.richPresenceFieldBase3 = new RichPresenceStateField(this, "saturation");
      this.queue.addSubSettings(new Setting[]{this.priority});
      this.basicCustomization.addSubSettings(new Setting[]{this.serverIP});
      this.advanced.addSubSettings(this.globals, this.mainMenu, this.inQueue, this.inGame);
      this.globals.addSubSettings(this.imageURL, this.globalDetails, this.globalState);
      this.mainMenu.addSubSettings(this.details, this.state2);
      this.inQueue.addSubSettings(this.details2, this.state);
      this.inGame.addSubSettings(this.details3, this.state3);
      this.registerSettings(this.mode, this.delay, this.queue, this.basicCustomization, this.advanced);
      this.registerFields();
   }

   private String applyPlaceholders(String str) {

      for (Iterator it = this.fields.iterator(); it.hasNext(); ) {
         RichPresenceFieldBase richPresenceFieldBase9 = (RichPresenceFieldBase)it.next();
         str = str.replace(richPresenceFieldBase9.getPlaceholder(), richPresenceFieldBase9.getValue());
      }

      return str;
   }

   @Override
   public void onEnable() {

      try {
         this.startTimestamp = System.currentTimeMillis();
         IPC_CLIENT.connect(new DiscordBuild[0]);
      } catch (Throwable e) {
         this.toggle();
         ILogger logger = this.getLogger();
         logger.error("Failed to connect to Discord Rich Presence", new Object[]{e});
         RusherHackClient.rusherHackClient.getNotificationManager().send(NotificationType.ERROR, "Discord Rich Presence failed to connect");
      }
   }

   @Subscribe
   private void onRusherHackUnload(EventRusherHack$Unload unload) {
      try {
         IPC_CLIENT.close();
      } catch (Throwable e) {
         ILogger logger = this.getLogger();
         logger.error("Failed to close Discord Rich Presence pipe", new Object[]{e});
      }
   }

   static {
      JsonArray array = new JsonArray();
      JsonObject json = new JsonObject();
      json.addProperty("label", "RusherHack");
      json.addProperty("url", "https://rusherhack.org/");
      array.add(json);
      builder.setButtons(array);
      IPC_CLIENT.setListener(new RichPresenceIpcListener());
   }

   @Override
   public void onDisable() {

      RichPresence richPresence;
      label13: {
         try {
            IPC_CLIENT.close();
         } catch (Throwable e) {
            ILogger logger = this.getLogger();
            logger.error("Failed to close Discord Rich Presence pipe", new Object[]{e});
            richPresence = this;
            break label13;
         }

         richPresence = this;
      }

      richPresence.queuePosition = -1;
   }

   private void registerFields() {
      this.fields.add(this.richPresenceFieldBase7);
      this.fields.add(this.richPresenceFieldBase);
      this.fields.add(this.richPresenceFieldBase8);
      this.fields.add(this.richPresenceFieldBase5);
      this.fields.add(this.richPresenceFieldBase4);
      this.fields.add(this.richPresenceFieldBase2);
      this.fields.add(this.richPresenceFieldBase6);
      this.fields.add(this.richPresenceFieldBase3);
   }

   private String getStateText() {
      if ((Boolean)this.globals.getValue() && !((String)this.globalState.getValue()).isEmpty()) {
         return this.applyPlaceholders((String)this.globalState.getValue());
      } else if (Globals.mc.level == null) {
         return this.applyPlaceholders((String)this.state2.getValue());
      } else if (Globals.mc.player != null) {
         return this.queuePosition != -1 ? this.applyPlaceholders((String)this.state.getValue()) : this.applyPlaceholders((String)this.state3.getValue());
      } else {
         return "null state";
      }
   }

   private String getDetailsText() {
      if ((Boolean)this.globals.getValue() && !((String)this.globalDetails.getValue()).isEmpty()) {
         return this.applyPlaceholders((String)this.globalDetails.getValue());
      } else if (Globals.mc.level == null) {
         return this.applyPlaceholders((String)this.details.getValue());
      } else if (Globals.mc.player != null) {
         return this.queuePosition != -1 ? this.applyPlaceholders((String)this.details2.getValue()) : this.applyPlaceholders((String)this.details3.getValue());
      } else {
         return "null state";
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      if ((Boolean)this.queue.getValue()) {
         Packet packet;
         if ((packet = receive.getPacket()) instanceof ClientboundSetSubtitleTextPacket) {
            String str;
            if ((str = ChatUtils.stripFormatting(((ClientboundSetSubtitleTextPacket)packet).text().getString())).startsWith("position in queue: ")) {
               try {
                  this.queuePosition = Integer.parseInt(str.replaceAll("[^0-9]", ""));
                  return;
               } catch (Throwable e) {
                  this.queuePosition = -1;
                  return;
               }
            }
         } else {
            Packet packet2;
            if ((packet2 = receive.getPacket()) instanceof ClientboundSystemChatPacket) {
               ClientboundSystemChatPacket packet3 = (ClientboundSystemChatPacket)packet2;
               if (Dimension.END.isLoaded()) {
                  if (!ChatUtils.stripFormatting(packet3.content().getString().toLowerCase()).contains("position in queue: ")) {
                     this.queuePosition = -1;
                     return;
                  }
               } else {
                  this.queuePosition = -1;
               }
            }
         }
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onUpdate(EventUpdate event) {
      if (this.timer2.passed(this.delay.getValue().longValue())) {
         CryptoUtils.executorService2.execute(() -> {
            long l = 74361955695519L;
            Setting[] settings = new Setting[0];
            if (Globals.mc.level == null) {
               this.queuePosition = this.queueLength = -1;
            }

            if (this.queuePosition != -1 && (Boolean)this.queue.getValue() && this.timer.passed(TimeUnit.MINUTES.toMillis(1L))) {
               RichPresence richPresence;
               label91: {
                  try {
                     int[] ints = QueueHud.fetchQueueLengths();
                     int n;
                     if ((Boolean)this.priority.getValue()) {
                        n = ints[1];
                     } else {
                        n = ints[0];
                     }

                     this.queueLength = n;
                  } catch (Throwable e) {
                     ILogger logger = this.getLogger();
                     logger.warn("Unable to update queue length", new Object[]{e});
                     richPresence = this;
                     break label91;
                  }

                  richPresence = this;
               }

               richPresence.timer.reset();
            }

            String str;
            String str2;
            String str3;
            RichPresence richPresence2;
            label87: {
               str3 = "large";
               richPresence2 = this;
               if (settings != null) {
                  if (this.mode.getValue().equals(RichPresenceMode.BASIC)) {
                     Minecraft minecraft = Globals.mc;
                     if (settings != null) {
                        if (Globals.mc.level == null) {
                           str = "Main Menu";
                           long l2 = 2333483331534786999L ^ l;
                           str2 = "https://rusherhack.org/";
                           richPresence2 = this;
                           break label87;
                        }

                        minecraft = Globals.mc;
                     }

                     if (minecraft.getCurrentServer() != null) {
                        str = "Playing on a server";
                        str2 = this.serverIP.getValue() ? "On " + Globals.mc.getCurrentServer().ip : "";
                        richPresence2 = this;
                     } else {
                        str = "Playing Singleplayer";
                        long l3 = 3802403290837192245L ^ l;
                        str2 = "https://rusherhack.org/";
                        richPresence2 = this;
                     }
                     break label87;
                  }

                  richPresence2 = this;
               }

               str = richPresence2.getDetailsText();
               str2 = richPresence2.getStateText();
            }

            label76: {
               int n2;
               label99: {
                  boolean flag = (Boolean)richPresence2.globals.getValue();
                  label74:
                  if (settings != null) {
                     if (flag) {
                        flag = ((String)this.imageURL.getValue()).isBlank();
                        if (settings == null) {
                           n2 = flag ? 1 : 0;
                           break label74;
                        }

                        if (!flag) {
                           str3 = (String)this.imageURL.getValue();
                        }
                     }

                     richPresence2 = this;
                     if (settings == null) {
                        n2 = this.queuePosition;
                        break label99;
                     }

                     n2 = this.queuePosition;
                  } else {
                     n2 = flag ? 1 : 0;
                  }

                  if (n2 != -1) {
                     this.partyMax = this.queueLength;
                     this.partySize = this.queuePosition;
                     if (settings != null) {
                        break label76;
                     }
                  }

                  richPresence2 = this;
               }

               richPresence2.partyMax = richPresence2.partySize = 1;
            }

            builder.setDetails(str).setState(str2).setLargeImage(str3, BuildInfo.VERSION).setParty("kek", this.partySize, this.partyMax, 0).setStartTimestamp(this.startTimestamp);
            IPCClient pcClient = IPC_CLIENT;
            if (settings != null) {
               if (!IPC_CLIENT.getStatus().equals(PipeStatus.CONNECTED)) {
                  return;
               }

               pcClient = IPC_CLIENT;
            }

            pcClient.sendRichPresence(builder.build());
         });
         this.timer2.reset();
      }
   }
}
