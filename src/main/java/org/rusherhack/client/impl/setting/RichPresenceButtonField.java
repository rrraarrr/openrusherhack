package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.client.RichPresence;

import org.rusherhack.client.api.Globals;

public final class RichPresenceButtonField extends RichPresenceFieldBase {
   public RichPresenceButtonField(RichPresence richPresence, String str) {
      super(str);
   }

   @Override
   public String getValue() {
      return Globals.mc.player == null ? "Unknown" : String.valueOf((int)Globals.mc.player.getHealth());
   }
}
