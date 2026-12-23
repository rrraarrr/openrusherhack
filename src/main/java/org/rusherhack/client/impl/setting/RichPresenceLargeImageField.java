package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.client.RichPresence;

import org.rusherhack.client.api.Globals;

public final class RichPresenceLargeImageField extends RichPresenceFieldBase {
   @Override
   public String getValue() {
      return Globals.mc.player == null ? "Unknown" : Globals.mc.player.getName().getString();
   }

   public RichPresenceLargeImageField(RichPresence richPresence, String str) {
      super(str);
   }
}
