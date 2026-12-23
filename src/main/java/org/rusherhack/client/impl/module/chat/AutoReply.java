package org.rusherhack.client.impl.module.chat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.objects.PlayerMessage;
import org.rusherhack.client.api.utils.objects.PlayerMessage$Whisper;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;
import org.rusherhack.core.utils.Timer;

public final class AutoReply extends ToggleableModule {
   private final BooleanSetting focusCheck = new BooleanSetting("FocusCheck", "Only trigger while not actively tabbed into the game", false);
   private final StringSetting triggerText = new StringSetting("TriggerText", "Text that must be in the message to trigger a reply", "");
   private final BooleanSetting whispers = new BooleanSetting("Whispers", "Trigger reply for whispers", true);
   private final StringSetting reply = new StringSetting("Reply", "The response for friends", "/msg [name] I am AFK right now, please message me later").setNameVisible(false);
   private final Timer timer = new Timer();
   private final BooleanSetting friends = new BooleanSetting("Friends", "Reply to friends", true);
   private final StringSetting replySetting = new StringSetting("Reply", "The response for enemies", "/msg [name] kys").setNameVisible(false);
   private final BooleanSetting globalChat = new BooleanSetting("GlobalChat", "Trigger reply for global chat messages", false);
   private final StringSetting stringSetting = new StringSetting( "Reply", "The response for random players", "/msg [name] Who are you? Are you relevant enough to be telling me such things?" ) .setNameVisible(false);
   private final BooleanSetting randoms = new BooleanSetting("Randoms", "Reply to randoms", true);
   private final NumberSetting<Float> triggerDelay = new NumberSetting<>("TriggerDelay", "The time to wait in seconds before being able to reply to another message", 1.0F, 0.0F, 5.0F) .incremental(0.1);
   private final StringSetting reply2 = new StringSetting("Reply", "The response for global chat messages", "Hello [name]");
   private final BooleanSetting mentions = new BooleanSetting("Mentions", "Trigger response on mention of the player's name", true);
   private final BooleanSetting enemies = new BooleanSetting("Enemies", "Reply to enemies", true);

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      if (!(Boolean)this.focusCheck.getValue() || !Globals.mc.isWindowActive()) {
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

         String str = ChatUtils.stripFormatting(component.getString());
         PlayerMessage playerMessage;
         if ((playerMessage = PlayerMessage.parse(str, true)).getSender() != null && !playerMessage.getSender().equalsIgnoreCase(Globals.mc.player.getName().getString())) {
            if (this.timer.passed(this.triggerDelay.getValue() * 1000.0F)) {
               if (playerMessage instanceof PlayerMessage$Whisper whisper) {
                  if (!(Boolean)this.whispers.getValue()) {
                     return;
                  }

                  String str2 = whisper.getSender();
                  if (RusherHackAPI.getRelationManager().isFriend(str2) && (Boolean)this.friends.getValue()) {
                     this.sendReply(((String)this.reply.getValue()).replace("[name]", str2));
                     return;
                  }

                  if (RusherHackAPI.getRelationManager().isEnemy(str2) && (Boolean)this.enemies.getValue()) {
                     this.sendReply(((String)this.replySetting.getValue()).replace("[name]", str2));
                     return;
                  }

                  if ((Boolean)this.randoms.getValue()) {
                     this.sendReply(((String)this.stringSetting.getValue()).replace("[name]", str2));
                     return;
                  }
               } else if ((Boolean)this.globalChat.getValue()) {
                  String text = playerMessage.getMessage();
                  boolean flag = (Boolean)this.mentions.getValue() && text.toLowerCase().contains(Globals.mc.player.getName().getString().toLowerCase());

                  boolean flag2 = !((String)this.triggerText.getValue()).isBlank() && text.toLowerCase().contains(((String)this.triggerText.getValue()).toLowerCase());

                  if (flag || flag2) {
                     this.sendReply(((String)this.reply2.getValue()).replace("[name]", playerMessage.getSender()));
                  }
               }
            }
         }
      }
   }

   public AutoReply() {
      super("AutoReply", "Automatically reply to messages", ModuleCategory.CHAT);
      this.globalChat.addSubSettings(this.mentions, this.triggerText, this.reply2);
      this.friends.addSubSettings(new Setting[]{this.reply});
      this.enemies.addSubSettings(new Setting[]{this.replySetting});
      this.randoms.addSubSettings(new Setting[]{this.stringSetting});
      this.whispers.addSubSettings(this.friends, this.enemies, this.randoms);
      this.registerSettings(this.globalChat, this.whispers, this.focusCheck, this.triggerDelay);
   }

   private void sendReply(String str) {
      if (!str.isBlank()) {
         AutoReply autoReply;
         if (str.startsWith("/")) {
            Globals.mc.player.connection.sendCommand(str.substring(1));
            autoReply = this;
         } else {
            Globals.mc.player.connection.sendChat(str);
            autoReply = this;
         }

         autoReply.timer.reset();
      }
   }
}
