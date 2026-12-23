package org.rusherhack.client.api.ui.window.content.component;

import java.util.function.Predicate;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.core.interfaces.INamed;

public final class ButtonComponent extends WindowContent implements INamed {
   private boolean pressed;
   private double height;
   private Runnable runnable;
   private Predicate<ButtonComponent> predicate = a -> {
      return true;
   };
   private double width;
   private String name;

   @Override
   public double getHeight() {
      return this.height > 0.0 ? this.height : this.getFontRenderer().getFontHeight() + 3.0;
   }

   public void onClick() {
      if (this.runnable != null && this.predicate.test(this)) {
         this.runnable.run();
      }
   }

   public void setHeight(double d) {
      this.height = d;
   }

   @Override
   public void renderContent(double d, double d2, WindowView windowView) {
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      return false;
   }

   public ButtonComponent(Window window, String str, Runnable task) {
      this(window, str, -1.0, -1.0, task);
   }

   public void setPressed(boolean flag) {
      this.pressed = flag;
   }

   public boolean isEnabled() {
      return this.predicate.test(this);
   }

   @Override
   public String getName() {
      return this.name;
   }

   public void setPredicate(Predicate<ButtonComponent> predicate2) {
      this.predicate = predicate2 == null ? a -> {
         return true;
      } : predicate2;
   }

   public void setWidth(double d) {
      this.width = d;
   }

   public boolean isPressed() {
      return this.pressed;
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      return false;
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      super.mouseReleased(d, d2, n);
      this.pressed = false;
   }

   public ButtonComponent(Window window, String str, double d, double d2, Runnable task) {
      super(window);
      this.pressed = false;
      this.name = str;
      this.width = d;
      this.height = d2;
      this.runnable = task;
   }

   public void setLabel(String str) {
      this.name = str;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHovered(d, d2) && n == 0 && this.predicate.test(this)) {
         boolean flag = this.pressed = true;
         this.onClick();
         return flag;
      } else {
         return false;
      }
   }

   public void setAction(Runnable task) {
      this.runnable = task;
   }

   @Override
   public double getWidth() {
      return this.width > 0.0 ? this.width : this.getFontRenderer().getStringWidth(this.name) + 4.0;
   }

   @Override
   public boolean charTyped(char ch) {
      return false;
   }
}
