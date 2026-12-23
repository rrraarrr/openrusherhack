package org.rusherhack.client.impl.module.render;
import java.awt.Color;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class RainbowEnchant extends ToggleableModule {
   public static final ColorSetting colorSetting;
   public static RainbowEnchant INSTANCE;
   public static final BooleanSetting strong = new BooleanSetting("Strong", true);

   public RainbowEnchant() {
      super("RainbowEnchant", "Makes the enchant glint rainbow", ModuleCategory.RENDER);
      INSTANCE = this;
      this.registerSettings(colorSetting, strong);
   }

   static {
      ColorSetting setting = new ColorSetting("Color", Color.RED);
      setting = setting.setRainbow(true);
      colorSetting = setting.setThemeSync(true);
   }
}
