package org.rusherhack.client.impl.setting;

import com.mojang.blaze3d.platform.Window;
import java.awt.Color;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class BackgroundGradientOption extends BackgroundOptionBase {
   private final ColorSetting top = new ColorSetting("Top", ColorUtils.transparency(Color.WHITE, 0));
   private final ColorSetting bottom;

   public BackgroundGradientOption() {
      super("Gradient");
      this.bottom = new ColorSetting("Bottom", ColorUtils.transparency(Color.CYAN, 64));
      Setting[] settings = new Setting[]{this.top, null};
      settings[1] = this.bottom;
      this.registerSubSettings(settings);
   }

   @Override
   public void render(int n, int n2, RenderContext context, IRenderer2D renderer) {
      Window window = Globals.mc.getWindow();
      int n3 = window.getGuiScaledWidth();
      int n4 = window.getGuiScaledHeight();
      renderer.begin(context.graphics());
      renderer.drawGradientRectangle(0.0, 0.0, 0.0, n4, n3, n4, this.top.getValueRGB(), this.bottom.getValueRGB());
      renderer.end();
   }
}
