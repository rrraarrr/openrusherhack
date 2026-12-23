package org.rusherhack.client.impl.gui.dock;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;
import org.rusherhack.client.impl.util.enums.DockSide;
import org.rusherhack.client.impl.util.switchmap.DockSwitchMap;

import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;

public abstract class DockItemBar<T extends DockItemBase> extends DockBarBase {
   public final int padding;
   public T hoveredItem = (T)null;

   public abstract List<T> getItems();

   @Override
   public void renderContent(RenderContext context, double d, double d2, double d3, double d4) {
      Matrix3x2fStack pose = context.pose();
      IRenderer2D renderer = this.getRenderer();
      Color color = this.getAccentColor();
      DockSide dockSide;
      boolean flag = !((dockSide = this.getDockSide()) != DockSide.TOP && dockSide != DockSide.BOTTOM);

      boolean flag2 = flag;
      List list = this.getItems();
      this.hoveredItem = null;
      pose.pushMatrix();
      if (this.isExpanded()) {
         pose.translate((float)(d + this.padding), (float)(d2 + this.padding));
         double d5 = d + this.padding;
         double d6 = d2 + this.padding;

         for (DockItemBase dockItemBase : (Iterable<DockItemBase>)list) {
            if (d3 >= this.getX() + d5 * this.getScale()
               && d3 <= this.getX() + (d5 + dockItemBase.getWidth()) * this.getScale()
               && d4 >= this.getY() + d6 * this.getScale()
               && d4 <= this.getY() + (d6 + dockItemBase.getHeight()) * this.getScale()) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag3 = flag;
            if (flag3) {
               this.hoveredItem = (T)dockItemBase;
            }

            Color color2 = new Color(0, 0, 0, 0);
            if (dockItemBase.isActive() || flag3) {
               boolean flag4;
               color2 = (flag4 = dockItemBase.isActive()) ? color : DockBarBase.color;
               if (flag3) {
                  color2 = flag4 ? color2.darker() : ClassicPanelItem.color;
               }
            }

            dockItemBase.drawBackground(renderer, this.isRounded(), this.getCornerRadius(), color2.getRGB());
            dockItemBase.render(context, d3, d4);
            if (flag2) {
               d5 += dockItemBase.getWidth() + this.padding;
               pose.translate((float)(dockItemBase.getWidth() + this.padding), 0.0F);
            } else {
               d6 += dockItemBase.getHeight() + this.padding;
               pose.translate(0.0F, (float)(dockItemBase.getHeight() + this.padding));
            }
         }
      }

      pose.popMatrix();
   }

   public DockItemBar(int n) {
      this.padding = n;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (super.mouseClicked(d, d2, n)) {
         if (this.hoveredItem != null) {
            this.hoveredItem.onClick();
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public double getHeight() {
      List list = this.getItems();
      switch (DockSwitchMap.ints[this.getDockSide().ordinal()]) {
         case 1:
         case 2:
            double d = this.padding;

            Iterator it;
            for (it = list.iterator(); it.hasNext(); ) {
               DockItemBase dockItemBase = (DockItemBase)it.next();
               d += dockItemBase.getHeight() + this.padding;
            }

            return d;
         default:
            double d2 = 0.0;
            Iterator it2 = list.iterator();

            while (it2.hasNext()) {
               DockItemBase dockItemBase2;
               if ((dockItemBase2 = (DockItemBase)it2.next()).getHeight() > d2) {
                  d2 = dockItemBase2.getHeight();
               }
            }

            return d2 + this.padding * 2;
      }
   }

   @Override
   public double getWidth() {
      List list = this.getItems();
      switch (DockSwitchMap.ints[this.getDockSide().ordinal()]) {
         case 1:
         case 2:
            double d = 0.0;
            Iterator it = list.iterator();

            while (it.hasNext()) {
               DockItemBase dockItemBase;
               if ((dockItemBase = (DockItemBase)it.next()).getWidth() > d) {
                  d = dockItemBase.getWidth();
               }
            }

            return d + this.padding * 2;
         default:
            double d2 = this.padding;

            Iterator it2;
            for (it2 = list.iterator(); it2.hasNext(); ) {
               DockItemBase dockItemBase2 = (DockItemBase)it2.next();
               d2 += dockItemBase2.getWidth() + this.padding;
            }

            return d2;
      }
   }
}