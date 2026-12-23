package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.hud.DurabilityHud;

import java.awt.Color;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.utils.ColorUtils;

public final class DurabilityHudColorSetting extends ColorSetting {
   @Override
   public boolean isThemeSync() {
      if (RusherHackAPI.getHudManager().isThemeColorSynced()) {
         return true;
      } else {
         return super.isThemeSync();
      }
   }

   @Override
   public Color getValue() {
      return RusherHackAPI.getHudManager().isGlobalColorSynced()
         ? ColorUtils.transparency(RusherHackAPI.getHudManager().getSecondaryColor(), this.getAlpha())
         : super.getValue();
   }

   public DurabilityHudColorSetting(DurabilityHud durabilityHud, String str, Color color) {
      super(str, color);
   }
}
