package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.hud.KeystrokesHud;

import java.awt.Color;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.utils.ColorUtils;

public final class KeystrokesColorSetting extends ColorSetting {
   @Override
   public boolean isThemeSync() {
      if (RusherHackAPI.getHudManager().isThemeColorSynced()) {
         return true;
      } else {
         return super.isThemeSync();
      }
   }

   public KeystrokesColorSetting(KeystrokesHud keystrokesHud, String str, Color color) {
      super(str, color);
   }

   @Override
   public Color getValue() {
      return RusherHackAPI.getHudManager().isGlobalColorSynced()
         ? ColorUtils.transparency(RusherHackAPI.getHudManager().getPrimaryColor(), this.getAlpha())
         : super.getValue();
   }
}
