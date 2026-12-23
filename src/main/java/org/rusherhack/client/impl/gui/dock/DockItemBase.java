package org.rusherhack.client.impl.gui.dock;

import org.rusherhack.client.api.render.IRenderable2D;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.ElementBase;
import org.rusherhack.core.utils.ColorUtils;

public abstract class DockItemBase extends ElementBase implements IRenderable2D {
   private int backgroundColor = 1;
   private final DockItemBar dockItemBar;

   public void drawBackground(IRenderer2D renderer, boolean flag, double d, int n) {
      int n2 = this.backgroundColor = ColorUtils.interpolateColor(this.backgroundColor, n, 0.3F);
      if (flag) {
         renderer.drawRoundedRectangle(0.0, 0.0, this.getWidth(), this.getHeight(), d, n2);
      } else {
         renderer.drawRectangle(0.0, 0.0, this.getWidth(), this.getHeight(), n2);
      }
   }

   public abstract void onClick();

   @Override
   public IFontRenderer getFontRenderer() {
      return this.dockItemBar.getFontRenderer();
   }

   @Override
   public IRenderer2D getRenderer() {
      return this.dockItemBar.getRenderer();
   }

   public DockItemBase(DockItemBar dockItemBar2) {
      this.dockItemBar = dockItemBar2;
   }

   public boolean isActive() {
      return false;
   }
}
