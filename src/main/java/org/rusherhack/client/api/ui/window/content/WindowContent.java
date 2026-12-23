package org.rusherhack.client.api.ui.window.content;

import java.util.ArrayList;
import java.util.List;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.core.interfaces.IClickable;
import org.rusherhack.core.interfaces.IScrollable;
import org.rusherhack.core.interfaces.ITickable;
import org.rusherhack.core.interfaces.ITypeable;

public abstract class WindowContent implements IClickable, ITypeable, IScrollable, ITickable {
   public double y;
   public final Window window;
   public double x;
   public List<ContextAction> contextMenu = new ArrayList<>();

   public abstract void renderContent(double d, double d2, WindowView windowView);

   public List<ContextAction> getContextMenu() {
      return this.contextMenu;
   }

   public IFontRenderer getFontRenderer() {
      return this.window.getFontRenderer();
   }

   public IRenderer2D getRenderer() {
      return this.window.getRenderer();
   }

   public void unfocus() {
   }

   public double getX() {
      return this.x;
   }

   public WindowContent(Window window2) {
      this.window = window2;
   }

   public abstract double getHeight();

   public Window getWindow() {
      return this.window;
   }

   public double getY() {
      return this.y;
   }

   public double setX(double d) {
      return this.x = d;
   }

   @Override
   public boolean isHovered(double d, double d2) {
      if (this.window.isHovered(d, d2) && d >= this.x && d <= this.x + this.getWidth() && d2 >= this.y && d2 <= this.y + this.getHeight()) {
         return true;
      } else {
         return false;
      }
   }

   public abstract double getWidth();

   public double setY(double d) {
      return this.y = d;
   }

   public void setContextMenu(List<ContextAction> list) {
      this.contextMenu = list;
   }
}
