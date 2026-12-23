package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.client.RichPresence;

import org.rusherhack.client.api.Globals;

public final class RichPresenceDetailsField extends RichPresenceFieldBase {
   @Override
   public String getValue() {
      return Globals.mc.player == null ? "Unknown" : String.valueOf(Globals.mc.player.getFoodData().getFoodLevel());
   }

   public RichPresenceDetailsField(RichPresence richPresence, String str) {
      super(str);
   }
}
