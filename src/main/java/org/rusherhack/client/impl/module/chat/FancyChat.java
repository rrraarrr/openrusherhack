package org.rusherhack.client.impl.module.chat;
import org.rusherhack.client.impl.util.enums.FancyChatMode;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.util.Random;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.events.client.chat.EventChatMessage;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class FancyChat extends ToggleableModule {
   private final String[] strings;
   private final String[] strings2;
   private final String[] strings3;
   private final String[] strings4;
   private final String[] strings5;
   private final String[] strings6;
   private final String[] strings7;
   private final String[] strings8;
   private final String[] suffixes;
   private final String[] strings9;
   private final String[] strings10;
   private final EnumSetting<FancyChatMode> mode = new EnumSetting<>("Mode", FancyChatMode.NHACK);
   private final String[] strings11;
   private final String[] strings12;
   private final String[] strings13;
   private final String[] strings14;
   private final String[] strings15;
   private final String[] strings16;
   private final String[] strings17;
   private final String[] strings18;
   private final String[] strings19;
   private final String[] strings20;
   private final String[] prefixes;
   private final String[] strings21;
   private final String[] strings22;
   private final String[] strings23;
   private final String[] strings24;
   private final String[] strings25;
   private final String[] strings26;
   private final String[] strings27;
   private final String[] strings28;
   private final String[] strings29;
   private final String[] strings30;
   private final String[] strings31;
   private final String[] strings32;
   private final String[] strings33;
   private final String[] strings34;
   private final String[] strings35;
   private final String[] strings36;

   private String toMd5(String str) {
      try {
         String str2;
         String str3 = str2 = new BigInteger(1, MessageDigest.getInstance("MD5").digest(str.getBytes())).toString(16);

         while (str3.length() < 32) {
            str3 = str2 = "0".concat(str2);
         }

         return str2;
      } catch (Throwable e) {
         ChatUtils.print("Failed to convert text to MD5 -> { " + e.getMessage());
         return str;
      }
   }

   @Subscribe
   private void onChatMessage(EventChatMessage event) {
      String text = event.getMessage();
      if (!event.getMessage().startsWith(RusherHackClient.rusherHackClient.getClientCommandManager().getPrefix()) && !text.startsWith("#")) {
         event.setMessage(
            switch ((FancyChatMode)this.mode.getValue()) {
               case NHACK -> {
                  StringBuilder sb = new StringBuilder();

                  for (int i = 0; i < text.toCharArray().length; i++) {
                     char ch;
                     if ((ch = text.toCharArray()[i]) == 'a' || ch == 'A') {
                        int n = new Random().nextInt(this.prefixes.length);
                        sb.append(this.prefixes[n]);
                     } else if (ch == 'b' || ch == 'B') {
                        int n2 = new Random().nextInt(this.strings19.length);
                        sb.append(this.strings19[n2]);
                     } else if (ch == 'c' || ch == 'C') {
                        int n3 = new Random().nextInt(this.strings8.length);
                        sb.append(this.strings8[n3]);
                     } else if (ch == 'd' || ch == 'D') {
                        int n4 = new Random().nextInt(this.strings32.length);
                        sb.append(this.strings32[n4]);
                     } else if (ch == 'e' || ch == 'E') {
                        int n5 = new Random().nextInt(this.strings28.length);
                        sb.append(this.strings28[n5]);
                     } else if (ch == 'f' || ch == 'F') {
                        int n6 = new Random().nextInt(this.strings33.length);
                        sb.append(this.strings33[n6]);
                     } else if (ch == 'g' || ch == 'G') {
                        int n7 = new Random().nextInt(this.strings20.length);
                        sb.append(this.strings20[n7]);
                     } else if (ch == 'h' || ch == 'H') {
                        int n8 = new Random().nextInt(this.strings7.length);
                        sb.append(this.strings7[n8]);
                     } else if (ch == 'i' || ch == 'I') {
                        int n9 = new Random().nextInt(this.strings31.length);
                        sb.append(this.strings31[n9]);
                     } else if (ch == 'j' || ch == 'J') {
                        int n10 = new Random().nextInt(this.strings15.length);
                        sb.append(this.strings15[n10]);
                     } else if (ch == 'k' || ch == 'K') {
                        int n11 = new Random().nextInt(this.strings5.length);
                        sb.append(this.strings5[n11]);
                     } else if (ch == 'l' || ch == 'L') {
                        int n12 = new Random().nextInt(this.strings30.length);
                        sb.append(this.strings30[n12]);
                     } else if (ch == 'm' || ch == 'M') {
                        int n13 = new Random().nextInt(this.strings4.length);
                        sb.append(this.strings4[n13]);
                     } else if (ch == 'n' || ch == 'N') {
                        int n14 = new Random().nextInt(this.strings9.length);
                        sb.append(this.strings9[n14]);
                     } else if (ch == 'o' || ch == 'O') {
                        int n15 = new Random().nextInt(this.strings6.length);
                        sb.append(this.strings6[n15]);
                     } else if (ch == 'p' || ch == 'P') {
                        int n16 = new Random().nextInt(this.strings22.length);
                        sb.append(this.strings22[n16]);
                     } else if (ch == 'q' || ch == 'Q') {
                        int n17 = new Random().nextInt(this.strings2.length);
                        sb.append(this.strings2[n17]);
                     } else if (ch == 'r' || ch == 'R') {
                        int n18 = new Random().nextInt(this.strings13.length);
                        sb.append(this.strings13[n18]);
                     } else if (ch == 's' || ch == 'S') {
                        int n19 = new Random().nextInt(this.strings18.length);
                        sb.append(this.strings18[n19]);
                     } else if (ch == 't' || ch == 'T') {
                        int n20 = new Random().nextInt(this.strings21.length);
                        sb.append(this.strings21[n20]);
                     } else if (ch == 'u' || ch == 'U') {
                        int n21 = new Random().nextInt(this.strings34.length);
                        sb.append(this.strings34[n21]);
                     } else if (ch == 'v' || ch == 'V') {
                        int n22 = new Random().nextInt(this.strings24.length);
                        sb.append(this.strings24[n22]);
                     } else if (ch == 'w' || ch == 'W') {
                        int n23 = new Random().nextInt(this.strings36.length);
                        sb.append(this.strings36[n23]);
                     } else if (ch == 'x' || ch == 'X') {
                        int n24 = new Random().nextInt(this.strings23.length);
                        sb.append(this.strings23[n24]);
                     } else if (ch == 'y' || ch == 'Y') {
                        int n25 = new Random().nextInt(this.strings12.length);
                        sb.append(this.strings12[n25]);
                     } else if (ch == 'z' || ch == 'Z') {
                        int n26 = new Random().nextInt(this.strings17.length);
                        sb.append(this.strings17[n26]);
                     } else if (ch == '0') {
                        int n27 = new Random().nextInt(this.strings10.length);
                        sb.append(this.strings10[n27]);
                     } else if (ch == '1') {
                        int n28 = new Random().nextInt(this.strings11.length);
                        sb.append(this.strings11[n28]);
                     } else if (ch == '2') {
                        int n29 = new Random().nextInt(this.strings16.length);
                        sb.append(this.strings16[n29]);
                     } else if (ch == '3') {
                        int n30 = new Random().nextInt(this.strings29.length);
                        sb.append(this.strings29[n30]);
                     } else if (ch == '4') {
                        int n31 = new Random().nextInt(this.strings35.length);
                        sb.append(this.strings35[n31]);
                     } else if (ch == '5') {
                        int n32 = new Random().nextInt(this.strings26.length);
                        sb.append(this.strings26[n32]);
                     } else if (ch == '6') {
                        int n33 = new Random().nextInt(this.strings14.length);
                        sb.append(this.strings14[n33]);
                     } else if (ch == '7') {
                        int n34 = new Random().nextInt(this.strings25.length);
                        sb.append(this.strings25[n34]);
                     } else if (ch == '8') {
                        int n35 = new Random().nextInt(this.strings3.length);
                        sb.append(this.strings3[n35]);
                     } else if (ch == '9') {
                        int n36 = new Random().nextInt(this.strings27.length);
                        sb.append(this.strings27[n36]);
                     } else if (ch == ' ') {
                        int n37 = new Random().nextInt(this.strings.length);
                        sb.append(this.strings[n37]);
                     } else if (ch == '!') {
                        int n38 = new Random().nextInt(this.suffixes.length);
                        sb.append(this.suffixes[n38]);
                     }
                  }

                  yield sb.toString();
               }
               case CLASSIC -> {
                  StringBuilder sb2 = new StringBuilder();
                  char[] chars;
                  int n39 = (chars = text.toCharArray()).length;

                  for (int j = 0; j < n39; j++) {
                     char ch2;
                     if ((ch2 = chars[j]) >= '!' && ch2 <= 128 && !"(){}[]|".contains(Character.toString(ch2))) {
                        sb2.append(new String(Character.toChars(ch2 + 'ﻠ')));
                     } else {
                        sb2.append(ch2);
                     }
                  }

                  yield sb2.toString();
               }
               case DERP -> {
                  char[] chars2 = text.toCharArray();

                  for (int k = 0; k < text.length(); ) {
                     chars2[k] = Character.isUpperCase(chars2[k]) ? Character.toLowerCase(chars2[k]) : Character.toUpperCase(chars2[k]);
                     k += 2;
                  }

                  yield new String(chars2);
               }
               case BRAILLE -> text.replace("a", "⠁")
                  .replace("b", "⠃")
                  .replace("c", "⠉")
                  .replace("d", "⠙")
                  .replace("e", "⠑")
                  .replace("f", "⠋")
                  .replace("g", "⠛")
                  .replace("h", "⠓")
                  .replace("i", "⠊")
                  .replace("j", "⠚")
                  .replace("k", "⠅")
                  .replace("l", "⠇")
                  .replace("m", "⠍")
                  .replace("n", "⠝")
                  .replace("o", "⠕")
                  .replace("p", "⠏")
                  .replace("q", "⠟")
                  .replace("r", "⠗")
                  .replace("s", "⠎")
                  .replace("t", "⠞")
                  .replace("u", "⠥")
                  .replace("v", "⠧")
                  .replace("w", "⠺")
                  .replace("x", "⠭")
                  .replace("y", "⠽")
                  .replace("z", "⠵");
               case MORSE_CODE -> text.replace("a", ".-")
                  .replace("b", "-...")
                  .replace("c", "-.-.")
                  .replace("d", "-..")
                  .replace("e", ".")
                  .replace("d", "-..")
                  .replace("g", "--.")
                  .replace("h", "....")
                  .replace("i", "..")
                  .replace("j", ".---")
                  .replace("k", "-.-")
                  .replace("l", ".-..")
                  .replace("m", "--")
                  .replace("n", "-.")
                  .replace("o", "---")
                  .replace("p", ".--.")
                  .replace("q", "--.-")
                  .replace("r", ".-.")
                  .replace("s", "...")
                  .replace("t", "-")
                  .replace("u", "..-")
                  .replace("v", "...-")
                  .replace("w", ".--")
                  .replace("x", "-..-")
                  .replace("y", "-.--")
                  .replace("z", "--..");
               case L33T -> text.replace("o", "0").replace("l", "1").replace("a", "4").replace("e", "3").replace("i", "!").replace("s", "$");
               case REVERSE -> new StringBuilder(text).reverse().toString();
               case MD5 -> this.toMd5(text);
               case UWU -> text.toLowerCase()
                     .replace("l", "w")
                     .replace("r", "w")
                     .replace("ve", "v")
                     .replace("is", "ish")
                     .replace("ove", "uv")
                     .replace("tha", "da")
                     .replace("the ", "da ")
                  + "~";
            }
         );
      }
   }

   public FancyChat() {
      super("FancyChat", "Makes your text look gamer", ModuleCategory.CHAT);
      String[] strings37 = new String[]{"₁", null, null};
      strings37[1] = "➀";
      strings37[2] = "１";
      this.strings11 = strings37;
      strings37 = new String[]{"₂", null, null};
      strings37[1] = "➁";
      strings37[2] = "２";
      this.strings16 = strings37;
      strings37 = new String[]{"₃", null, null};
      strings37[1] = "➂";
      strings37[2] = "３";
      this.strings29 = strings37;
      String[] strings38 = new String[]{"₄", null, null};
      strings38[1] = "➃";
      strings38[2] = "４";
      this.strings35 = strings38;
      strings38 = new String[]{"₅", null, null};
      strings38[1] = "➄";
      strings38[2] = "５";
      this.strings26 = strings38;
      strings37 = new String[]{"₆", null, null};
      strings37[1] = "➅";
      strings37[2] = "６";
      this.strings14 = strings37;
      strings37 = new String[]{"₇", null, null};
      strings37[1] = "➆";
      strings37[2] = "７";
      this.strings25 = strings37;
      strings37 = new String[]{"₈", null, null};
      strings37[1] = "➇";
      strings37[2] = "８";
      this.strings3 = strings37;
      strings37 = new String[]{"₉", null, null};
      strings37[1] = "➈";
      strings37[2] = "９";
      this.strings27 = strings37;
      strings37 = new String[]{"₀", null, null, null};
      strings37[1] = "⁰";
      strings37[2] = "⓪";
      strings37[3] = "０";
      this.strings10 = strings37;
      this.suffixes = new String[]{"！"};
      strings37 = new String[]{"≋", null, null, null, null};
      strings37[1] = "░";
      strings37[2] = "♥";
      strings37[3] = "•";
      strings37[4] = "─";
      this.strings = strings37;
      strings37 = new String[]{"⒜", null, null, null, null, null};
      strings37[1] = "⒜";
      strings37[2] = "ⓐ";
      strings37[3] = "ａ";
      strings37[4] = "ⓐ";
      strings37[5] = "ａ";
      this.prefixes = strings37;
      strings37 = new String[]{"⒝", null, null, null, null, null};
      strings37[1] = "ⓑ";
      strings37[2] = "ｂ";
      strings37[3] = "⒝";
      strings37[4] = "ⓑ";
      strings37[5] = "ｂ";
      this.strings19 = strings37;
      strings37 = new String[]{"⒞", null, null};
      strings37[1] = "ⓒ";
      strings37[2] = "ｃ";
      this.strings8 = strings37;
      strings37 = new String[]{"⒟", null, null};
      strings37[1] = "ⓓ";
      strings37[2] = "ｄ";
      this.strings32 = strings37;
      strings37 = new String[]{"ⓔ", null, null};
      strings37[1] = "⒠";
      strings37[2] = "ｅ";
      this.strings28 = strings37;
      strings37 = new String[]{"ｆ", null, null};
      strings37[1] = "ⓕ";
      strings37[2] = "⒡";
      this.strings33 = strings37;
      strings37 = new String[]{"⒢", null, null};
      strings37[1] = "ⓖ";
      strings37[2] = "ｇ";
      this.strings20 = strings37;
      strings37 = new String[]{"ⓗ", null, null};
      strings37[1] = "⒣";
      strings37[2] = "ｈ";
      this.strings7 = strings37;
      strings37 = new String[]{"ｉ", null, null};
      strings37[1] = "ⓘ";
      strings37[2] = "⒤";
      this.strings31 = strings37;
      strings37 = new String[]{"ⓙ", null, null};
      strings37[1] = "⒥";
      strings37[2] = "ｊ";
      this.strings15 = strings37;
      strings37 = new String[]{"ｋ", null, null};
      strings37[1] = "⒦";
      strings37[2] = "ｋ";
      this.strings5 = strings37;
      strings37 = new String[]{"ｌ", null, null};
      strings37[1] = "⒧";
      strings37[2] = "ⓛ";
      this.strings30 = strings37;
      strings37 = new String[]{"ⓜ", null, null};
      strings37[1] = "⒨";
      strings37[2] = "ｍ";
      this.strings4 = strings37;
      strings37 = new String[]{"ｎ", null, null};
      strings37[1] = "⒩";
      strings37[2] = "ⓝ";
      this.strings9 = strings37;
      strings37 = new String[]{"⒪", null, null};
      strings37[1] = "ⓞ";
      strings37[2] = "ｏ";
      this.strings6 = strings37;
      strings37 = new String[]{"ⓟ", null, null};
      strings37[1] = "⒫";
      strings37[2] = "ｐ";
      this.strings22 = strings37;
      strings37 = new String[]{"⒬", null, null};
      strings37[1] = "ⓠ";
      strings37[2] = "ｑ";
      this.strings2 = strings37;
      strings37 = new String[]{"⒭", null, null};
      strings37[1] = "ⓡ";
      strings37[2] = "ｒ";
      this.strings13 = strings37;
      strings37 = new String[]{"ｓ", null, null};
      strings37[1] = "⒮";
      strings37[2] = "ⓢ";
      this.strings18 = strings37;
      strings37 = new String[]{"ⓣ", null, null};
      strings37[1] = "⒯";
      strings37[2] = "ｔ";
      this.strings21 = strings37;
      strings37 = new String[]{"⒰", null, null};
      strings37[1] = "ⓤ";
      strings37[2] = "ｕ";
      this.strings34 = strings37;
      strings37 = new String[]{"ｖ", null, null};
      strings37[1] = "⒱";
      strings37[2] = "ⓥ";
      this.strings24 = strings37;
      strings37 = new String[]{"ⓦ", null, null};
      strings37[1] = "⒲";
      strings37[2] = "ｗ";
      this.strings36 = strings37;
      strings37 = new String[]{"ｘ", null, null};
      strings37[1] = "⒳";
      strings37[2] = "ⓧ";
      this.strings23 = strings37;
      strings37 = new String[]{"ⓨ", null, null};
      strings37[1] = "⒴";
      strings37[2] = "ｙ";
      this.strings12 = strings37;
      strings37 = new String[]{"ｚ", null, null};
      strings37[1] = "⒵";
      strings37[2] = "ⓩ";
      this.strings17 = strings37;
      this.registerSettings(new Setting[]{this.mode});
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }
}
