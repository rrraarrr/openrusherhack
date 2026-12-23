package org.rusherhack.client.impl.gui.panel;
import org.rusherhack.client.impl.util.enums.ItemIndicatorSide;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.panel.IPanelItem;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.client.api.ui.panel.PanelItemBase;
import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.animation.Easing;
import org.rusherhack.core.utils.ColorUtils;

public abstract class ClassicPanelItem extends PanelItemBase<ClassicPanelItem> {
   private final Animation animation;
   public static final Color color = new Color(1677721600, true);
   public static final int HEADER_HEIGHT = 12;
   private double x;
   private double y;
   private boolean opened;
   public static final Color color2 = ColorUtils.transparency(Color.BLACK, 50);
   private static final long s = 100L;

   @Override
   public void render(RenderContext context, double d, double d2) {
      if (this.hasSubItems()) {
         this.drawExpandIndicator(this.getPanel().getFontRenderer());
         if (this.opened || this.animation.isPlaying()) {
            this.renderPart(context, d, d2);
         }
      }
   }

   @Override
   public double getHeight(boolean flag) {
      double d = 0.0;
      if (flag && (this.opened || this.animation.isPlaying()) && this.hasSubItems()) {
         d++;

         for (Iterator it = this.getVisibleSubItems().iterator(); it.hasNext(); ) {
            IPanelItem panelItem = (IPanelItem)it.next();
            d += panelItem.getHeight(true) + 1.0;
         }

         if (this.animation.isPlaying()) {
            d *= this.animation.get();
         }
      }

      return 12.0 + d;
   }

   static {
   }

   public double getY() {
      return this.y;
   }

   public void renderPart(RenderContext context, double d, double d2) {
      Matrix3x2fStack pose = context.pose();
      IRenderer2D renderer = this.getPanel().getRenderer();
      float f = 13.0F;
      double d3 = this.x + 2.0;
      double d4 = this.y + f;
      double d5 = this.getHeight(true) - f + 1.0;
      renderer.scissorBox(0.0, f - 1.0F, this.getWidth(), d5);
      renderer.drawRectangle(0.0, f - 1.0F, this.getWidth(), d5, 855638016);
      pose.pushMatrix();
      pose.translate(2.0F, f);
      Iterator it = this.getVisibleSubItems().iterator();

      for (Iterator it2 = it; it2.hasNext(); it2 = it) {
         ClassicPanelItem classicPanelItem = (ClassicPanelItem)it.next();
         boolean flag = false;
         if (d4 + classicPanelItem.getHeight(true) < this.getPanel().getY() + f) {
            flag = true;
         }

         if (d4 > this.getPanel().getY() + this.getPanel().getHeight() + f) {
            flag = true;
         }

         classicPanelItem.setPosition(d3, d4);
         if (!flag) {
            classicPanelItem.render(context, d, d2);
         }

         pose.translate(0.0F, (float)(classicPanelItem.getHeight(true) + 1.0));
         d4 += classicPanelItem.getHeight(true) + 1.0;
      }

      pose.popMatrix();
      renderer.popScissorBox();
   }

   public List<ClassicPanelItem> getVisibleSubItems() {
      ArrayList<ClassicPanelItem> list;
      (list = new ArrayList<>(this.getSubItemList())).removeIf(a -> {
         if (!a.isVisible()) {
            return true;
         } else {
            return false;
         }
      });
      return list;
   }

   @Override
   public double getWidth() {
      ClassicPanelItem classicPanelItem;
      if ((classicPanelItem = (ClassicPanelItem)this.getParent()) != null) {
         return classicPanelItem.getParent() != null ? classicPanelItem.getWidth() - 2.0 : classicPanelItem.getWidth() - 3.0;
      } else {
         return this.getPanel().getWidth() - 4.0;
      }
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {

      for (Iterator it = this.getVisibleSubItems().iterator(); it.hasNext(); ) {
         ((ClassicPanelItem)it.next()).mouseReleased(d, d2, n);
      }

      super.mouseReleased(d, d2, n);
   }

   public boolean isOffscreen() {
      double y2 = this.getY();
      if (!(y2 + this.getHeight(true) < this.getPanel().getY()) && !(this.getY() > this.getPanel().getY() + this.getPanel().getHeight())) {
         return false;
      }

      return true;
   }

   public void setOpened(boolean flag) {
      if (this.opened != flag) {
         this.opened = flag;
         boolean flag2 = !flag;

         this.animation.setDirection(flag2).play();
      }
   }

   public boolean isHeaderHovered(double d, double d2) {
      return this.isHovered(d, d2, false);
   }

   public boolean hasSubItems() {
      if (!this.getVisibleSubItems().isEmpty()) {
         return true;
      } else {
         return false;
      }
   }

   public boolean isOpened() {
      return this.opened;
   }

   public void setPosition(double d, double d2) {
      this.x = d;
      this.y = d2;
   }

   public ClassicPanelItem(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem) {
      super(panelBase, classicPanelItem);
      this.animation = new Animation(Easing.BEZIER_CURVE, s);
      this.opened = false;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if ((n == 1 || n == 2) && this.hasSubItems() && this.isHeaderHovered(d, d2)) {
         boolean flag = !this.opened;

         this.setOpened(flag);
         return true;
      } else {
         if (this.opened) {
            Iterator it = this.getVisibleSubItems().iterator();

            while (it.hasNext()) {
               if (((ClassicPanelItem)it.next()).mouseClicked(d, d2, n)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public ClassicPanelItem getHoveredItem(double d, double d2) {
      if (this.isHovered(d, d2, true)) {
         Iterator it = this.getVisibleSubItems().iterator();

         while (it.hasNext()) {
            ClassicPanelItem classicPanelItem;
            if ((classicPanelItem = ((ClassicPanelItem)it.next()).getHoveredItem(d, d2)) != null) {
               return classicPanelItem;
            }
         }

         if (this.isHeaderHovered(d, d2)) {
            return this;
         }
      }

      return null;
   }

   @Override
   public boolean charTyped(char ch) {
      Iterator it = this.getVisibleSubItems().iterator();

      while (it.hasNext()) {
         if (((ClassicPanelItem)it.next()).charTyped(ch)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      Iterator it = this.getVisibleSubItems().iterator();

      while (it.hasNext()) {
         if (((ClassicPanelItem)it.next()).keyTyped(n, n2, n3)) {
            return true;
         }
      }

      return false;
   }

   public double getX() {
      return this.x;
   }

   public void drawExpandIndicator(IFontRenderer font) {
      if (ClassicTheme.indicator.getValue().equals(ItemIndicatorSide.VERTICAL)) {
         int n;
         int n2 = n = 0;

         while (true) {
            byte b;
            if (this.opened) {
               b = 1;
            } else {
               b = 3;
            }

            if (n2 >= b) {
               break;
            }

            double d = this.getWidth() - 5.0;
            double d2 = 3 - 3 * n;
            n++;
            font.drawString(".", d, d2, -1);
            n2 = n;
         }
      } else {
         String str = this.opened ? "." : "...";
         double d3 = font.getStringWidth(str);
         font.drawString(str, this.getWidth() - d3 - 1.0, 2.0, -1);
      }
   }

   @Override
   public boolean isHovered(double d, double d2, boolean flag) {
      if (this.getPanel().isHovered(d, d2)
         && d >= this.x
         && d <= this.x + this.getWidth()
         && d2 >= this.y
         && d2 <= this.y + this.getHeight(flag) + 0.5) {
         return true;
      } else {
         return false;
      }
   }
}
