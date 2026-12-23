package org.rusherhack.client.impl.module.chat;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.impl.util.SpammerMessageEntry;
import org.rusherhack.client.impl.command.SpammerCommand;

import java.io.File;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.config.Configuration;
import org.rusherhack.client.api.config.TextConfiguration;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;
import org.rusherhack.core.utils.Timer;

public final class Spammer extends ToggleableModule {
   private int messageIndex;
   private TextConfiguration textConfiguration;
   private final EnumSetting<SpammerMode> mode = new EnumSetting<>("Mode", "Choose how messages are picked from the spammer file", SpammerMode.IN_ORDER);
   private final SpammerMessageEntry spammerMessageEntry;
   private final NumberSetting<Double> delay = new NumberSetting<>("Delay", 5.0, 0.1, 30.0);
   private final StringSetting file = new StringSetting("File", "Choose which file to use for spammer", "default.txt").onChange(a -> {
      this.reloadMessages(false);
      this.refreshFiles();
   });
   private final Timer timer = new Timer();
   private final BooleanSetting whisper = new BooleanSetting("Whisper", "Privately message players on the server rather than post in public chat", false);
   private final StringSetting command = new StringSetting("Command", "msg");
   private final NumberSetting<Double> randomDelay = new NumberSetting<>("RandomDelay", 0.0, 0.0, 10.0);

   @Override
   public String getMetadata() {
      return this.messageIndex + "/" + this.spammerMessageEntry.getLines().size();
   }

   @Override
   public void onDisable() {
      this.messageIndex = 0;
   }

   private String getRandomPlayer(Predicate<PlayerInfo> predicate) {
      Predicate<PlayerInfo> predicate2 = a -> {
         if (!a.getProfile().equals(Globals.mc.player.getGameProfile())) {
            return true;
         } else {
            return false;
         }
      };
      if (predicate != null) {
         predicate2 = predicate2.and(predicate);
      }

      List list;
      return (list = ServerState.serverState.getOnlinePlayers().stream().filter(predicate2).toList()).isEmpty()
         ? null
         : ((PlayerInfo)list.get(new Random().nextInt(list.size()))).getProfile().name();
   }

   public void reloadMessages(boolean flag) {
      if (flag) {
         this.textConfiguration.write(this.spammerMessageEntry);
      }

      this.textConfiguration = TextConfiguration.createConfiguration("spammer", ((String)this.file.getValue()).replace(".txt", "")).allowNewLines();
      this.textConfiguration.read(this.spammerMessageEntry);
      this.messageIndex = 0;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.timer.passed((this.delay.getValue() + new Random().nextDouble() * this.randomDelay.getValue()) * 1000.0)) {
         List list;
         if (!(list = this.spammerMessageEntry.getLines()).isEmpty()) {
            Spammer spammer;
            label23: {
               switch ((SpammerMode)this.mode.getValue()) {
                  case IN_ORDER:
                     if (this.messageIndex >= list.size()) {
                        this.messageIndex = 0;
                     }

                     this.sendMessage((String)list.get(this.messageIndex));
                     this.messageIndex++;
                     if (this.messageIndex >= list.size()) {
                        spammer = this;
                        this.messageIndex = 0;
                        break label23;
                     }
                     break;
                  case RANDOM:
                     this.sendMessage((String)list.get(new Random().nextInt(list.size())));
               }

               spammer = this;
            }

            spammer.timer.reset();
         }
      }
   }

   @Override
   public void onEnable() {
      this.reloadMessages(false);
      this.refreshFiles();
   }

   public void refreshFiles() {
      this.file.getOptions().clear();
      File file2;
      if ((file2 = Configuration.CONFIG_DIRECTORY.resolve("spammer").toFile()).exists()) {
         File[] files;
         int n = (files = file2.listFiles()).length;

         for (int i = 0; i < n; i++) {
            File file3;
            if ((file3 = files[i]).getName().endsWith(".txt")) {
               this.file.addOptions(new String[]{file3.getName()});
            }
         }
      }
   }

   public Spammer() {
      super("Spammer", "Spams chat", ModuleCategory.CHAT);
      this.messageIndex = 0;
      this.spammerMessageEntry = new SpammerMessageEntry();
      this.textConfiguration = TextConfiguration.createConfiguration("spammer", "default").allowNewLines();
      this.whisper.addSubSettings(new Setting[]{this.command});
      boolean flag = !this.textConfiguration.getFile().exists();

      this.reloadMessages(flag);
      this.refreshFiles();
      this.registerSettings(this.file, this.mode, this.whisper, this.delay, this.randomDelay);
   }

   private void sendMessage(String str) {
      String str2;
      if (str.contains("<random_player>") && (str2 = this.getRandomPlayer(null)) != null) {
         str = str.replace("<random_player>", str2);
      }

      String str3;
      if (str.contains("<random_player_friend>")
         && (str3 = this.getRandomPlayer(a -> RusherHackAPI.getRelationManager().isFriend(a.getProfile().name()))) != null) {
         str = str.replace("<random_player_friend>", str3);
      }

      String str4;
      if (str.contains("<random_player_nonfriend>") && (str4 = this.getRandomPlayer(a2 -> {
         if (!RusherHackAPI.getRelationManager().isFriend(a2.getProfile().name())) {
            return true;
         } else {
            return false;
         }
      })) != null) {
         str = str.replace("<random_player_nonfriend>", str4);
      }

      String str5;
      if (str.contains("<random_player_enemy>") && (str5 = this.getRandomPlayer(a3 -> RusherHackAPI.getRelationManager().isEnemy(a3.getProfile().name()))) != null) {
         str = str.replace("<random_player_enemy>", str5);
      }

      if ((Boolean)this.whisper.getValue()) {
         String str6 = this.getRandomPlayer(null);
         Globals.mc.player.connection.sendCommand((String)this.command.getValue() + " " + str6 + " " + str);
      } else {
         if (str.startsWith("/")) {
            int n = str.length();
            if (n > 1) {
               Globals.mc.player.connection.sendCommand(str.substring(1));
               return;
            }
         }

         Globals.mc.player.connection.sendChat(str);
      }
   }

   public ModuleCommand buildCommand() {
      return new SpammerCommand(this, this);
   }

   @Override
   public org.rusherhack.client.api.feature.command.ModuleCommand createCommand() { return this.buildCommand(); }
}
