package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.gui.dock.DockItemBar;
import org.rusherhack.client.impl.gui.dock.DockItemBase;

import org.rusherhack.client.api.render.RenderContext;

public abstract class DockTextItem extends DockItemBase {
   @Override
   public double getWidth() {
      return this.getFontRenderer().getStringWidth(this.getText()) + 4.0;
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      this.getFontRenderer().drawString(this.getText(), 2.0, 1.5, -1);
   }

   @Override
   public double getHeight() {
      return this.getFontRenderer().getFontHeight() + 2.0;
   }

   public DockTextItem(DockItemBar dockItemBar) {
      super(dockItemBar);
   }

   public abstract String getText();
}
