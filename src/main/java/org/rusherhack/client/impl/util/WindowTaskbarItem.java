package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.gui.dock.DockItemBase;
import org.rusherhack.client.impl.gui.dock.WindowTaskbarDock;
import org.rusherhack.client.impl.gui.screen.WindowsScreen;

import org.joml.Matrix3x2fStack;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.core.utils.ColorUtils;

public final class WindowTaskbarItem extends DockItemBase {
   public final Window window;
   public final WindowTaskbarDock windowTaskbarDock;

   @Override
   public boolean isActive() {
      if (!this.window.isHidden()) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onClick() {
      Window window2 = this.window;
      boolean flag = !this.window.isHidden();

      window2.setHidden(flag);
      RusherHackAPI.schedule(() -> RusherHackClient.rusherHackClient.getWindowManager().moveToTop(this.window));
   }

   public WindowTaskbarItem(WindowTaskbarDock windowTaskbarDock2, WindowTaskbarDock windowTaskbarDock3, Window window2) {
      super(windowTaskbarDock3);
      this.windowTaskbarDock = windowTaskbarDock2;
      this.window = window2;
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      Matrix3x2fStack pose = context.pose();
      double x = this.getX();
      double y = this.getY();
      this.getWidth();
      double height = this.getHeight();
      double d3 = this.windowTaskbarDock.getIconSize();
      double d4 = x + WindowTaskbarDock.getItemPadding3(this.windowTaskbarDock);
      double d5 = y + WindowTaskbarDock.getItemPadding2(this.windowTaskbarDock);
      Matrix3x2fStack pose2;
      if (this.window.renderIcon(d4, d5, d3, d3)) {
         pose2 = pose;
      } else {
         renderer.drawRectangle(d4, d5, d3, d3, ColorUtils.brightness(RusherHackClient.rusherHackClient.getThemeManager().getWindowsTheme().getPrimaryColor().getRGB(), 0.5F));
         renderer.drawGraphicRectangle(WindowsScreen.defaultIconIcon, d4, d5, d3, d3);
         pose2 = pose;
      }

      pose2.pushMatrix();
      pose.translate((float)(x + d3 + 5.0), (float)(y + (height - font.getFontHeight() * 0.8) / 2.0));
      pose.scale(0.8F, 0.8F);
      font.drawString(this.window.getDisplayName(), 0.0, 0.0, -1);
      pose.popMatrix();
   }

   @Override
   public double getHeight() {
      return 18 + WindowTaskbarDock.getItemPadding(this.windowTaskbarDock) * 2;
   }

   @Override
   public double getWidth() {
      return this.windowTaskbarDock.getMaxItemWidth();
   }
}
