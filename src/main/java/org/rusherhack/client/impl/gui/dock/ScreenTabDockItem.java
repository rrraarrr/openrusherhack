package org.rusherhack.client.impl.gui.dock;
import org.rusherhack.client.impl.gui.screen.RusherHackScreen;

import net.minecraft.client.gui.screens.Screen;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.render.graphic.IGraphic;

public final class ScreenTabDockItem extends DockItemBase {
   private final RusherHackScreen rusherHackScreen;

   @Override
   public boolean isActive() {
      if (Globals.mc.screen == this.rusherHackScreen) {
         return true;
      } else {
         return false;
      }
   }

   public ScreenTabDockItem(HudEditorDock hudEditorDock, RusherHackScreen rusherHackScreen2) {
      super(hudEditorDock);
      this.rusherHackScreen = rusherHackScreen2;
   }

   @Override
   public double getWidth() {
      return this.getHeight();
   }

   @Override
   public double getHeight() {
      return this.rusherHackScreen.getGraphic() != null ? 30.0 + this.getFontRenderer().getFontHeight() / 2.0 : this.getFontRenderer().getFontHeight() + 2.0;
   }

   @Override
   public void onClick() {
      Screen screen = Globals.mc.screen;
      if (Globals.mc.screen != this.rusherHackScreen) {
         RusherHackScreen rusherHackScreen2 = this.rusherHackScreen;
         this.rusherHackScreen.setParentScreen(screen);
         Globals.mc.setScreen(rusherHackScreen2);
      }
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      Matrix3x2fStack pose = context.pose();
      IGraphic graphic = this.rusherHackScreen.getGraphic();
      String name = this.rusherHackScreen.getDisplayName();
      if (graphic != null) {
         double d3 = this.getHeight() / 2.0 - 12.0;
         renderer.drawGraphicRectangle(graphic, d3, d3 - 3.0, 24.0, 24.0);
         double d4 = font.getStringWidth(name) * 0.6;
         double d5 = 0.5 + this.getWidth() / 2.0 - d4 / 2.0;
         pose.pushMatrix();
         pose.translate((float)d5, 28.0F);
         pose.scale(0.6F, 0.6F);
         font.drawString(name, 0.0, 0.0, -1, true);
         pose.popMatrix();
      } else {
         font.drawString(name, 1.0, 1.0, -1, true);
      }
   }
}
