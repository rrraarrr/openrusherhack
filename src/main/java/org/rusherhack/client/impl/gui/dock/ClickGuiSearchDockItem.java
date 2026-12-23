package org.rusherhack.client.impl.gui.dock;

import java.io.IOException;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.graphic.IGraphic;
import org.rusherhack.client.api.render.graphic.VectorGraphic;

public final class ClickGuiSearchDockItem extends DockItemBase {
   public final ClickGuiDock clickGuiDock;
   private final IGraphic graphic;

   public ClickGuiSearchDockItem(ClickGuiDock clickGuiDock2, ClickGuiDock clickGuiDock3) {
      super(clickGuiDock3);
      this.clickGuiDock = clickGuiDock2;

      VectorGraphic vectorGraphic;
      ClickGuiSearchDockItem clickGuiSearchDockItem;
      label13: {
         try {
            vectorGraphic = new VectorGraphic("rusherhack/graphics/magnify.svg", 64, 64);
         } catch (Exception e) {
            vectorGraphic = null;
            clickGuiSearchDockItem = this;
            break label13;
         }

         clickGuiSearchDockItem = this;
      }

      this.graphic = vectorGraphic;
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      if (this.graphic != null) {
         double d3 = this.getHeight() - 3.0;
         this.getRenderer().drawGraphicRectangle(this.graphic, 1.5, 1.5, d3, d3);
      }
   }

   @Override
   public void onClick() {
      this.clickGuiDock.focusSearch();
   }

   @Override
   public double getWidth() {
      return this.getHeight();
   }

   @Override
   public double getHeight() {
      return this.getFontRenderer().getFontHeight() + 2.0;
   }
}
