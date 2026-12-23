package org.rusherhack.client.impl.module.chat;
import org.rusherhack.client.impl.util.enums.GreeterDisplayMode;
import org.rusherhack.client.impl.module.client.HUD;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Random;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.network.EventPlayerConnection;
import org.rusherhack.client.api.events.network.EventPlayerConnection$Action;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class Greeter extends ToggleableModule {
   private final NumberSetting<Float> delay = new NumberSetting<>("Delay", 1.0F, 0.0F, 10.0F).setVisibility(() -> this.enumSetting.getValue() != GreeterDisplayMode.OFF);
   private File file;
   private final BooleanSetting leaves = new BooleanSetting("Leaves", true);
   private final BooleanSetting joins = new BooleanSetting("Joins", true);
   private final EnumSetting<GreeterFilter> filter = new EnumSetting<>("Filter", GreeterFilter.ALL);
   private final WeakHashMap<String, EventPlayerConnection$Action> weakHashMap;
   private File file2;
   private final EnumSetting<GreeterDisplayMode> enumSetting = new EnumSetting<>(
      "ClientSide", "Whether the messages should be written locally or in public game chat", GreeterDisplayMode.CHAT
   );
   private final Timer timer = new Timer();

   @Subscribe
   private void onPlayerConnection(EventPlayerConnection event) {
      EventPlayerConnection$Action action = event.getAction();
      String str;
      if (StringUtil.isValidPlayerName(str = event.getName())) {
         if (!this.filter.getValue().equals(GreeterFilter.FRIENDS) || RusherHackAPI.getRelationManager().isFriend(str)) {
            if (!this.weakHashMap.containsKey(str) || !this.weakHashMap.get(str).equals(action)) {
               Greeter greeter;
               if ((Boolean)this.leaves.getValue() && action.equals(EventPlayerConnection$Action.LEAVE)) {
                  greeter = this;
                  this.sendGreeting(str, this.file2);
               } else {
                  if ((Boolean)this.joins.getValue() && action.equals(EventPlayerConnection$Action.JOIN)) {
                     this.sendGreeting(str, this.file);
                  }

                  greeter = this;
               }

               greeter.weakHashMap.put(str, action);
            }
         }
      }
   }

   private void sendGreeting(String str, File file3) {
      if (!this.enumSetting.getValue().equals(GreeterDisplayMode.OFF) || this.timer.passed(this.delay.getValue() * 1000.0F)) {
         try {
            String str2 = this.pickRandomMessage(str, file3);
            Greeter greeter;
            switch ((GreeterDisplayMode)this.enumSetting.getValue()) {
               case OFF:
                  Globals.mc.player.connection.sendChat(str2);
                  greeter = this;
                  break;
               case CHAT:
                  ChatUtils.print(Component.literal(str2).withStyle(ChatFormatting.GRAY));
                  greeter = this;
                  break;
               case HUD:
                  this.sendNotification(NotificationType.INFO, str2, str.hashCode());
               default:
                  greeter = this;
            }

            greeter.timer.reset();
         } catch (Throwable e) {
         }
      }
   }

   private String pickRandomMessage(String str, File file3) throws java.io.IOException {
      FileInputStream fileInputStream = new FileInputStream(file3.getAbsolutePath());
      DataInputStream dataInputStream = new DataInputStream(fileInputStream);
      BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(dataInputStream));
      ArrayList list = new ArrayList();
      BufferedReader bufferedReader2 = bufferedReader;

      String str2;
      while ((str2 = bufferedReader2.readLine()) != null) {
         String str3 = str2.replaceAll("!p", str);
         bufferedReader2 = bufferedReader;
         list.add(str3);
      }

      bufferedReader.close();
      return (String)list.get(new Random().nextInt(list.size()));
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.weakHashMap.clear();
   }

   public Greeter() {
      super("Greeter", "Send a message when players join or leave the server", ModuleCategory.CHAT);
      this.weakHashMap = new WeakHashMap<>();

      try {
         File file3;
         (file3 = RusherHackAPI.getConfigPath().resolve("greeter").toFile()).mkdirs();
         this.file = new File(file3, "JoinMessages.txt");
         if (!this.file.exists()) {
            this.file.createNewFile();
            BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(this.file));
            bufferedWriter.write("Hello, !p\r\nWelcome, !p\r\nGreetings, !p");
            bufferedWriter.close();
         }

         this.file2 = new File(file3, "LeaveMessages.txt");
         if (!this.file2.exists()) {
            this.file2.createNewFile();
            BufferedWriter bufferedWriter2;
            (bufferedWriter2 = new BufferedWriter(new FileWriter(this.file2))).write("Goodbye, !p\r\nBye, !p\r\nCya, !p");
            bufferedWriter2.close();
         }
      } catch (Throwable e) {
         ILogger logger = this.getLogger();
         logger.error("Failed to generate Greeter files", new Object[]{e});
      }

      this.registerSettings(this.enumSetting, this.filter, this.joins, this.leaves, this.delay);
   }
}
