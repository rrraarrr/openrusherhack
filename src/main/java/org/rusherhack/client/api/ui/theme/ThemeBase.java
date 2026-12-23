package org.rusherhack.client.api.ui.theme;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.Setting;

public abstract class ThemeBase implements ITheme {
   private final ColorSetting color;
   private final List<Setting<?>> settings;
   private final String description;
   private final String name;

   public ThemeBase(String str, String str2, Color color2) {
      super();

      this.settings = new ArrayList<>();
      this.color = new ColorSetting("Color", new Color(0, 100, 255, 200)).setThemeSync(false).setThemeSyncAllowed(false);
      this.name = str;
      this.description = str2;
      this.color.setValue(color2);
      this.registerSettings(new Setting[]{this.color});
   }

   @Override
   public Color getPrimaryColor() {
      return this.color.getValue();
   }

   @Override
   public List<Setting<?>> getSettings() {
      return this.settings;
   }

   @Override
   public String getDescription() {
      return this.description;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public ColorSetting getColorSetting() {
      return this.color;
   }
}
