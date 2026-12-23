package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.gui.screen.ClickGuiScreen;

import org.rusherhack.client.api.feature.hud.ResizeableHudElement;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.graphic.IGraphic;

public final class ResizingTestHud extends ResizeableHudElement {
   @Override
   public double getHeight() {
      return 64.0;
   }

   public ResizingTestHud() {
      super("Resizing Test");
   }

   @Override
   public void renderContent(RenderContext context, double d, double d2) {
      IGraphic graphic = ClickGuiScreen.clickguiIcon;
      this.getRenderer().drawGraphicRectangle(graphic, 0.0, 0.0, 64.0, 64.0);
   }

   @Override
   public double getWidth() {
      return 64.0;
   }
}
