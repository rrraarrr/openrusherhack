package org.rusherhack.client.api.utils;

import java.util.HashSet;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;

public final class ChatUtils implements Globals {
   public static final HashSet<String> REPLY_COMMANDS = new HashSet<>(List.of("r", "reply", "l", "last"));
   public static final String SECTION_SIGN = "§";
   public static final HashSet<String> MESSAGE_COMMANDS = new HashSet<>(List.of("w", "msg", "pm", "t", "tell", "whisper", "r", "reply", "l", "last"));

   public static void print(Component component) {
      int n = RusherHackAPI.colors().primaryColor().getRealValue().getRGB();
      print(component, n, Style.EMPTY.withColor(n), 0);
   }

   public static void print(String str, Style style) {
      print(Component.literal(str).withStyle(style));
   }

   public static String stripFormatting(String str) {
      return ChatFormatting.stripFormatting(str);
   }

   public static void print(Component component, int n, Style style, int n2) {
      RusherHackAPI.getNotificationManager().chat(component, n, style, n2);
   }

   public static void print(String str) {
      print(str, Style.EMPTY);
   }
}
