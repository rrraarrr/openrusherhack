package org.rusherhack.client.impl.hud;
import org.rusherhack.client.BuildInfo;
import org.rusherhack.client.api.feature.hud.HudElement$SnapPoint;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class WatermarkHud extends TextHudElement {
   private final StringSetting text = new StringSetting("Text", "rusherhack");
   private final BooleanSetting showGitHash = new BooleanSetting("Show Git Hash", true).setVisibility(() -> false);

   public WatermarkHud() {
      super("Watermark", false);
      this.setDescription("RusherHack's watermark");
      this.setToggled(true);
      this.setSnapPoint(HudElement$SnapPoint.TOP_LEFT);
      this.registerSettings(new Setting[]{this.text});
      this.registerSettings(new Setting[]{this.showGitHash});
   }

   @Override
   public String getText() {
      String str = (String)this.text.getValue();
      String str2 = BuildInfo.VERSION;
      return str.replace("+", "") + " [" + str2 + "]";
   }
}
