package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.client.RichPresence;

import org.rusherhack.client.api.Globals;

public final class RichPresenceStateField extends RichPresenceFieldBase {
   @Override
   public String getValue() {
      return Globals.mc.player == null ? "Unknown" : String.valueOf(Globals.mc.player.getFoodData().getSaturationLevel());
   }

   public RichPresenceStateField(RichPresence richPresence, String str) {
      super(str);
   }
}
