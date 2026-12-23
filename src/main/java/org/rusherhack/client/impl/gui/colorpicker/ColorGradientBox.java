package org.rusherhack.client.impl.gui.colorpicker;
import org.rusherhack.client.impl.gui.panel.ClassicTheme;

import java.awt.Color;
import java.util.function.Function;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.graphic.IGraphic;

public final class ColorGradientBox extends ColorPickerControlBase {
   private final IGraphic graphic;
   private final ColorChannelTextField colorChannelTextField;
   private final double xOffset;
   private final String tooltip;
   private final Function<ColorChannelTextField, Boolean> function;
   private long flashStartTime = 0L;

   @Override
   public void render(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      renderer.drawRectangle(this.xOffset, super.yOffset, this.getWidth(), this.getHeight(), 2.0F, Color.BLACK.getRGB(), ClassicTheme.INSTANCE.getPrimaryColor().getRGB());
      renderer.drawGraphicRectangle(this.graphic, this.xOffset, super.yOffset, this.getWidth(), this.getHeight());
      long l;
      if ((l = System.currentTimeMillis() - this.flashStartTime) <= 2000L) {
         float f = 1.0F - (float)(l - 1000L) / 1000.0F;
         renderer.drawGraphicRectangle(ColorPickerPopup.graphic2, this.xOffset, super.yOffset, this.getWidth(), this.getHeight(), f, 0.0);
      }

      if (this.isHovered(d, d2)) {
         ClassicTheme.INSTANCE.requestTooltip(this.tooltip);
      }
   }

   @Override
   public boolean isHovered(double d, double d2) {
      if (d >= super.parentPopup.getX() + this.xOffset
         && d <= super.parentPopup.getX() + this.xOffset + this.getWidth()
         && d2 >= super.parentPopup.getY() + super.yOffset
         && d2 <= super.parentPopup.getY() + super.yOffset + this.getHeight()) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public double getHeight() {
      return 12.0;
   }

   @Override
   public double getWidth() {
      return 12.0;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.function.apply(this.colorChannelTextField)) {
         this.flashStartTime = System.currentTimeMillis();
      }

      return true;
   }

   public ColorGradientBox(ColorPickerPopup colorPickerPopup, String str, double d, double d2, ColorPickerPopup colorPickerPopup2, ColorChannelTextField colorChannelTextField2, Function function2, IGraphic graphic2) {
      super(colorPickerPopup, d2, colorPickerPopup2);
      this.tooltip = str;
      this.xOffset = d;
      this.colorChannelTextField = colorChannelTextField2;
      this.function = function2;
      this.graphic = graphic2;
   }
}
