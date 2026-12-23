package org.rusherhack.client.api.feature.hud;

import java.awt.Color;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.utils.ColorUtils;

public final class TextHudElement$2 extends ColorSetting {
   public TextHudElement$2(TextHudElement textHudElement, String str, Color color) {
      super(str, color);
   }

   @Override
   public Color getValue() {
      return RusherHackAPI.getHudManager().isGlobalColorSynced()
         ? ColorUtils.transparency(RusherHackAPI.getHudManager().getSecondaryColor(), this.getAlpha())
         : super.getValue();
   }

   @Override
   public boolean isThemeSync() {
      if (RusherHackAPI.getHudManager().isThemeColorSynced()) {
         return true;
      } else {
         return super.isThemeSync();
      }
   }
}
