package org.rusherhack.client.impl.gui.dock;
import org.rusherhack.client.impl.util.enums.DockSide;

import com.mojang.blaze3d.platform.Window;
import java.awt.Color;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.IRenderable2D;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.ui.ScaledElementBase;
import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.animation.Easing;
import org.rusherhack.core.interfaces.IClickable;
import org.rusherhack.core.interfaces.ITickable;
import org.rusherhack.core.interfaces.ITypeable;
import org.rusherhack.core.utils.ColorUtils;

public abstract class DockBarBase extends ScaledElementBase implements IRenderable2D, IClickable, ITypeable, ITickable {
   public static final Color color = new Color(0.0F, 0.0F, 0.0F, 0.5F);
   private DockSide dockSide = DockSide.TOP;
   public final Animation animation;
   private boolean hovered;
   private boolean expanded = false;
   private boolean focused;
   private static final long j = 100L;

   public abstract void renderContent(RenderContext context, double d, double d2, double d3, double d4);

   public boolean isTrue() {
      return true;
   }

   public boolean isCurrentlyHovered() {
      return this.hovered;
   }

   public void setFocused(boolean flag) {
      this.focused = flag;
   }

   public double getCornerRadius() {
      return 3.0;
   }

   public double getExpandProgress() {
      return this.animation.get();
   }

   @Override
   public boolean charTyped(char ch) {
      return false;
   }

   public boolean isRounded() {
      return true;
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      DockBarBase dockBarBase;
      DockBarBase dockBarBase2;
      label24: {
         dockBarBase = this;
         if (dockBarBase.isTrue()) {
            Window window = Globals.mc.getWindow();
            double d3 = window.getGuiScaledWidth() / 2.0;
            double d4 = window.getGuiScaledHeight() / 2.0;
            switch (dockBarBase.getDockSide()) {
               case LEFT:
                  dockBarBase2 = dockBarBase;
                  dockBarBase.setX(0.0);
                  dockBarBase.setY(d4 - dockBarBase.getScaledHeight() / 2.0);
                  break label24;
               case RIGHT:
                  dockBarBase2 = dockBarBase;
                  dockBarBase.setX(window.getGuiScaledWidth() - dockBarBase.getScaledWidth());
                  dockBarBase.setY(d4 - dockBarBase.getScaledHeight() / 2.0);
                  break label24;
               case BOTTOM:
                  dockBarBase2 = dockBarBase;
                  dockBarBase.setX(d3 - dockBarBase.getScaledWidth() / 2.0);
                  dockBarBase.setY(window.getGuiScaledHeight() - dockBarBase.getScaledHeight());
                  break label24;
               case TOP:
                  dockBarBase.setX(d3 - dockBarBase.getScaledWidth() / 2.0);
                  dockBarBase.setY(0.0);
            }
         }

         dockBarBase2 = dockBarBase;
      }

      double d5 = dockBarBase2.getScale();
      dockBarBase.hovered = dockBarBase.isHovered(d, d2);
      int n = dockBarBase.getBackgroundColor();
      int n2 = ColorUtils.transparency(dockBarBase.getAccentColor().getRGB(), 1.0F);
      IRenderer2D renderer = dockBarBase.getRenderer();
      Matrix3x2fStack pose = context.pose();
      boolean flag;
      if (!(flag = renderer.isBuilding())) {
         renderer.begin(context.graphics(), dockBarBase.getFontRenderer());
      }

      pose.pushMatrix();
      pose.translate((float)dockBarBase.getX(), (float)dockBarBase.getY());
      pose.scale((float)d5, (float)d5);
      dockBarBase.drawBackground(0.0, 0.0, dockBarBase.getWidth(), dockBarBase.getHeight(), n, n2, renderer);
      dockBarBase.renderContent(context, 0.0, 0.0, d, d2);
      pose.popMatrix();
      if (!flag) {
         renderer.end();
      }
   }

   @Override
   public void tick() {
   }

   public abstract Color getAccentColor();

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isCurrentlyHovered()) {
         int n2 = 4 ^ 5;
         int n3 = 4 ^ 5;
         this.setExpanded(true);
         this.setFocused((n3 != 0));
         return (n2 != 0);
      } else {
         this.setExpanded(false);
         this.setFocused(false);
         return false;
      }
   }

   public boolean isExpanded() {
      return this.expanded;
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      return false;
   }

   public boolean hasOutline() {
      return false;
   }

   public void setExpanded(boolean flag) {
      if (this.expanded != flag) {
         this.expanded = flag;
         boolean flag2 = !flag;

         this.animation.setDirection(flag2).play();
      }
   }

   public DockBarBase() {
      this.hovered = false;
      this.focused = false;
      this.animation = new Animation(Easing.LINEAR, j);
   }

   public DockSide getDockSide() {
      return this.dockSide;
   }

   @Override
   public double getX() {
      double x = super.getX();
      double d = this.getWidth() - this.getCornerRadius();
      switch (this.getDockSide().ordinal()) {
         case 0:
            return x - d + d * this.getExpandProgress();
         case 1:
            return x + d - d * this.getExpandProgress();
         default:
            return x;
      }
   }

   @Override
   public boolean isHovered(double d, double d2) {
      if (d >= this.getX() && d <= this.getX() + this.getScaledWidth() && d2 >= this.getY() && d2 <= this.getY() + this.getScaledHeight()) {
         return true;
      } else {
         return false;
      }
   }

   public int getBackgroundColor() {
      return color.getRGB();
   }

   public void drawBackground(double d, double d2, double d3, double d4, int n, int n2, IRenderer2D renderer) {
      if (this.isRounded()) {
         double d5 = this.getCornerRadius();
         IRenderer2D renderer2;
         switch (this.getDockSide().ordinal()) {
            case 0:
               d -= d5;
               d3 += d5;
               renderer2 = renderer;
               break;
            case 1:
               d3 += d5;
               renderer2 = renderer;
               break;
            case 2:
               d4 += d5;
               renderer2 = renderer;
               break;
            case 3:
               d2 -= d5;
               d4 += d5;
            default:
               renderer2 = renderer;
         }

         float f;
         int n3;
         if (this.hasOutline()) {
            f = 1.0F;
            n3 = n;
         } else {
            f = 0.0F;
            n3 = n;
         }

         renderer2.drawRoundedRectangle(d, d2, d3, d4, d5, f, n3, n2);
      } else {
         renderer.drawRectangle(d, d2, d3, d4, 1.0F, n, n2);
      }
   }

   public void setDockSide(DockSide dockSide2) {
      this.dockSide = dockSide2;
   }

   public boolean isFocused() {
      return this.focused;
   }

   @Override
   public double getY() {
      double y = super.getY();
      double d = this.getHeight() - this.getCornerRadius();
      switch (this.getDockSide().ordinal()) {
         case 2:
            return y + d - d * this.getExpandProgress();
         case 3:
            return y - d + d * this.getExpandProgress();
         default:
            return y;
      }
   }
}
