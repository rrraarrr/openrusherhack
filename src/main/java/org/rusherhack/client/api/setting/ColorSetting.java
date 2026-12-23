package org.rusherhack.client.api.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public class ColorSetting extends Setting<Color> {
   private ColorSetting$RainbowMode rainbowMode;
   private boolean themeSyncAllowed;
   private int rainbowOffset;
   private boolean rainbowAllowed;
   private boolean themeSync;
   private boolean rainbow = false;
   private boolean alphaAllowed;

   public float getSaturation() {
      float[] floats = Color.RGBtoHSB(this.getRed(), this.getGreen(), this.getBlue(), (float[])null);
      return floats[1];
   }

   public float getBrightness() {
      return Color.RGBtoHSB(this.getRed(), this.getGreen(), this.getBlue(), (float[])null)[2];
   }

   public int getValueRGB() {
      return this.getValue().getRGB();
   }

   public void setRainbowOffset(int n) {
      this.rainbowOffset = n;
   }

   public float getHue() {
      return Color.RGBtoHSB(this.getRed(), this.getGreen(), this.getBlue(), (float[])null)[0];
   }

   public ColorSetting setRainbowAllowed(boolean flag) {
      this.rainbowAllowed = flag;
      return this;
   }

   public int getAlpha() {
      return this.isAlphaAllowed() ? ((Color)super.getValue()).getAlpha() : 255;
   }

   public void setRed(int n) {
      this.setValue(new Color(n, ((Color)super.getValue()).getGreen(), ((Color)super.getValue()).getBlue(), this.getAlpha()));
   }

   public int getRed() {
      return this.getValue().getRed();
   }

   public boolean isThemeSyncAllowed() {
      return this.themeSyncAllowed;
   }

   public boolean isAlphaAllowed() {
      return this.alphaAllowed;
   }

   public ColorSetting setThemeSyncAllowed(boolean flag) {
      this.themeSyncAllowed = flag;
      return this;
   }

   public int getRainbowWithOffset(int n) {
      return ColorUtils.transparency(
         this.isThemeSync() ? RusherHackAPI.colors().primaryColor().getRainbowWithOffset(n) : RusherHackAPI.colors().getRainbowColor(this, n),
         this.getAlpha()
      );
   }

   public void setRainbowMode(ColorSetting$RainbowMode rainbowMode2) {
      this.rainbowMode = rainbowMode2;
   }

   public boolean isRainbow() {
      if (this.isThemeSync()) {
         return RusherHackAPI.colors().primaryColor().isRainbow();
      } else if (this.rainbowAllowed && this.rainbow) {
         return true;
      } else {
         return false;
      }
   }

   public boolean isThemeSync() {
      if (this.themeSyncAllowed && this.themeSync) {
         return true;
      } else {
         return false;
      }
   }

   public ColorSetting setDescription(String str) {
      return (ColorSetting)super.setDescription(str);
   }

   @Override
   public boolean deserializeValue(JsonElement element) {
      if (!element.isJsonObject()) {
         return false;
      }

      JsonObject json;
      if (!(json = element.getAsJsonObject()).has("rgba")) {
         return false;
      }

      int n = json.get("rgba").getAsInt();
      this.setValue(new Color(n, true));
      if (json.has("themeSync")) {
         this.themeSync = json.get("themeSync").getAsBoolean();
      }

      if (json.has("rainbow")) {
         this.rainbow = json.get("rainbow").getAsBoolean();
      }

      if (json.has("rainbowMode")) {
         this.rainbowMode = ColorSetting$RainbowMode.valueOf(json.get("rainbowMode").getAsString());
      }

      if (json.has("rainbowOffset")) {
         this.rainbowOffset = json.get("rainbowOffset").getAsInt();
      }

      return true;
   }

   public ColorSetting setHidden(boolean flag) {
      return (ColorSetting)super.setHidden(flag);
   }

   public ColorSetting setShouldSerialize(boolean flag) {
      return (ColorSetting)super.setShouldSerialize(flag);
   }

   @Override
   public JsonElement serializeValue() {
      JsonObject json;
      (json = new JsonObject()).addProperty("rgba", ((Color)super.getValue()).getRGB());
      json.addProperty("themeSync", this.themeSync);
      json.addProperty("rainbow", this.rainbow);
      json.addProperty("rainbowMode", this.rainbowMode.name());
      json.addProperty("rainbowOffset", this.rainbowOffset);
      return json;
   }

   public ColorSetting onChange(Runnable task) {
      return (ColorSetting)super.onChange(task);
   }

   public void setHue(float f) {
      float[] floats = Color.RGBtoHSB(((Color)super.getValue()).getRed(), ((Color)super.getValue()).getGreen(), ((Color)super.getValue()).getBlue(), (float[])null);
      this.setValue(ColorUtils.transparency(Color.getHSBColor(f, floats[1], floats[2]), this.getAlpha()));
   }

   public int getGreen() {
      return this.getValue().getGreen();
   }

   public ColorSetting setThemeSync(boolean flag) {
      this.themeSync = flag;
      return this;
   }

   public boolean isRainbowAllowed() {
      return this.rainbowAllowed;
   }

   public ColorSetting$RainbowMode getRainbowMode() {
      return this.rainbowMode;
   }

   public void setBlue(int n) {
      this.setValue(new Color(((Color)super.getValue()).getRed(), ((Color)super.getValue()).getGreen(), n, this.getAlpha()));
   }

   @Override
   public String getDisplayValue() {
      return this.isRainbow() ? "Rainbow" : Integer.toHexString(this.getValue().getRGB());
   }

   @Deprecated
   public void setAlphaAllowed(int n) {
      this.setAlpha(n);
   }

   public ColorSetting onChange(Consumer<Color> consumer) {
      return (ColorSetting)super.onChange(consumer);
   }

   public ColorSetting(String str, String str2, int n) {
      this(str, str2, new Color(n));
   }

   public Color getValue() {
      if (this.isThemeSync()) {
         return ColorUtils.transparency(RusherHackAPI.colors().primaryColor().getValue(), this.getAlpha());
      } else if (this.isRainbow()) {
         int n = this.getRainbowWithOffset(this.rainbowOffset);
         return new Color(n, true);
      } else {
         return (Color)super.getValue();
      }
   }

   public ColorSetting(String str, String str2, Color color) {
      super(str, str2, color);
      this.rainbowAllowed = true;
      this.rainbowMode = ColorSetting$RainbowMode.DEFAULT;
      this.rainbowOffset = 0;
      this.alphaAllowed = true;
      this.themeSync = false;
      this.themeSyncAllowed = true;
   }

   public Color parseValue(String str, boolean flag) {
      Color color;
      if ((color = ColorUtils.parseColor(str)) != null && flag) {
         this.setValue(color);
      }

      return color;
   }

   public ColorSetting setAlphaAllowed(boolean flag) {
      this.alphaAllowed = flag;
      return this;
   }

   public int getRainbowOffset() {
      return this.rainbowOffset;
   }

   public int getBlue() {
      return this.getValue().getBlue();
   }

   public void setAlpha(int n) {
      if (this.isAlphaAllowed()) {
         this.setValue(ColorUtils.transparency((Color)super.getValue(), n));
      }
   }

   public ColorSetting(String str, Color color) {
      this(str, "", color);
   }

   public void setGreen(int n) {
      this.setValue(new Color(((Color)super.getValue()).getRed(), n, ((Color)super.getValue()).getBlue(), this.getAlpha()));
   }

   public ColorSetting setVisibility(BooleanSupplier booleanSupplier) {
      return (ColorSetting)super.setVisibility(booleanSupplier);
   }

   public Color getRealValue() {
      return (Color)super.getValue();
   }

   public ColorSetting setRainbow(boolean flag) {
      this.rainbow = flag;
      return this;
   }
}
