package org.rusherhack.client.api.utils.objects;

import java.util.Iterator;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;

public class PlayerMessage {
   private final String message;
   private final String sender;

   public PlayerMessage(String str, String str2) {
      this.sender = str;
      this.message = str2;
   }

   public String getSender() {
      return this.sender;
   }

   public static PlayerMessage parse(String str, boolean flag) {
      String str2 = str;
      if (str2 == null) {
         return new PlayerMessage(null, "");
      }

      String[] strings = str2.split(" ");
      String str3 = null;
      boolean flag2 = false;
      boolean flag3 = false;
      int n;
      int n2 = n = 0;

      String str4;
      String str5;
      boolean flag4;
      while (true) {
         if (n2 >= Math.min(strings.length, 5)) {
            flag4 = flag3;
            break;
         }

         String str6;
         String str7;
         label74: {
            str7 = strings[n];
            str6 = str2.substring(str2.indexOf(str7) + str7.length()).trim();
            if (str3 == null) {
               if (str7.startsWith("<") && str7.endsWith(">")) {
                  int n3 = 1;
                  n3 = str7.length();
                  str3 = str7.substring(1, n3 - 1);
                  str2 = str6;
                  flag4 = flag3;
                  break;
               }

               if (!flag && Globals.mc.player != null) {
                  String str8 = str7.replace(":", "");
                  Iterator it = RusherHackAPI.getServerState().getOnlinePlayers().iterator();

                  while (it.hasNext()) {
                     if (((PlayerInfo)it.next()).getProfile().name().equalsIgnoreCase(str8)) {
                        str3 = str8;
                        str4 = str2;
                        break label74;
                     }
                  }
               }
            }

            str4 = str2;
         }

         label61: {
            if (str4.contains(":")) {
               if (n > 0 && str7.equalsIgnoreCase("whispers:")) {
                  String str9 = strings[n - 1];
                  flag2 = true;
                  str3 = str9;
                  str5 = str7;
                  break label61;
               }

               if (str7.toLowerCase().contains("whisper") && !str7.replace(":", "").equalsIgnoreCase(str3)) {
                  flag2 = true;
                  str5 = str7;
                  break label61;
               }

               if (str7.equalsIgnoreCase("to") && str3 == null) {
                  flag3 = true;
               }
            }

            str5 = str7;
         }

         if (str5.endsWith(":")) {
            str2 = str6;
            flag4 = flag3;
            break;
         }

         n2 = ++n;
      }

      if (flag4) {
         String name = Globals.mc.getUser().getName();
         return new PlayerMessage$Whisper(name, str3, str2);
      } else {
         return flag2 ? new PlayerMessage$Whisper(str3, Globals.mc.getUser().getName(), str2) : new PlayerMessage(str3, str2);
      }
   }

   public String getMessage() {
      return this.message;
   }
}
