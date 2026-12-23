package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.client.RichPresence;

import org.rusherhack.client.api.Globals;

public final class RichPresenceSmallTextField extends RichPresenceFieldBase {
   public RichPresenceSmallTextField(RichPresence richPresence, String str) {
      super(str);
   }

   @Override
   public String getValue() {
      if (Globals.mc.level == null) {
         return "Unknown";
      } else {
         return Globals.mc.getCurrentServer() == null ? "Singleplayer" : Globals.mc.getCurrentServer().ip;
      }
   }
}
