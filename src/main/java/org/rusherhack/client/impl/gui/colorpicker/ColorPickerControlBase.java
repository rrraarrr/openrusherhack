package org.rusherhack.client.impl.gui.colorpicker;

import org.rusherhack.client.api.render.IRenderable2D;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.core.interfaces.IClickable;
import org.rusherhack.core.interfaces.ITypeable;

public abstract class ColorPickerControlBase implements IClickable, ITypeable, IRenderable2D {
   public final ColorPickerPopup popup;
   public final ColorPickerPopup parentPopup;
   public final double yOffset;

   @Override
   public boolean charTyped(char ch) {
      return false;
   }

   @Override
   public boolean isHovered(double d, double d2) {
      if (d >= this.parentPopup.getX()
         && d <= this.parentPopup.getX() + this.getWidth()
         && d2 >= this.parentPopup.getY() + this.yOffset
         && d2 <= this.parentPopup.getY() + this.yOffset + this.getHeight()) {
         return true;
      } else {
         return false;
      }
   }

   public double getBottomY() {
      return this.yOffset + this.getHeight() + 1.0;
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      return false;
   }

   @Override
   public IRenderer2D getRenderer() {
      return this.parentPopup.getPanel().getRenderer();
   }

   @Override
   public IFontRenderer getFontRenderer() {
      return this.parentPopup.getPanel().getFontRenderer();
   }

   public double getWidth() {
      return this.parentPopup.getWidth() - 2.0;
   }

   public abstract double getHeight();

   public ColorPickerControlBase(ColorPickerPopup colorPickerPopup, double d, ColorPickerPopup colorPickerPopup2) {
      this.popup = colorPickerPopup;
      this.yOffset = d;
      this.parentPopup = colorPickerPopup2;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      this.popup.colorSetting.setThemeSync(false);
      return false;
   }
}
