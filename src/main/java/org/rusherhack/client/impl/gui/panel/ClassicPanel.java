package org.rusherhack.client.impl.gui.panel;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.feature.hud.HudElement;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;
import org.rusherhack.client.api.utils.objects.Scrollbar;
import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.animation.Easing;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.interfaces.IDraggable;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.Timer;

public class ClassicPanel extends PanelBase<ClassicPanelItem> implements IDraggable {
   private int headerColor;
   private double dragOffsetY;
   private ClassicPanelItem lastHoveredItem;
   private final Scrollbar scrollbar;
   private int tooltipAlphaColor;
   private boolean dragging;
   private boolean showTooltip;
   private ClassicPanelItem hoveredItem;
   private ClassicPanelItem hoveredSubItem;
   private final Timer timer;
   public static final int DEFAULT_HEADER_COLOR;
   public static final Color color = new Color(0.0F, 0.0F, 0.0F, 0.5F);
   public static final int DEFAULT_BG_COLOR;
   private double dragOffsetX;
   private final Animation animation;
   private boolean opened;

   public boolean isOpened() {
      return this.opened;
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      Iterator it = this.getVisibleItems().iterator();

      label21:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            ClassicPanelItem classicPanelItem;
            if (!(classicPanelItem = (ClassicPanelItem)it.next()).isOffscreen()) {
               if (classicPanelItem.keyTyped(n, n2, n3)) {
                  break label21;
               }
               continue label21;
            }
         }

         return false;
      }

      return true;
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      this.showTooltip = false;
      this.hoveredSubItem = null;
      Matrix3x2fStack pose = context.pose();
      IRenderer2D renderer = this.getRenderer();
      Color color2 = ClassicTheme.INSTANCE.getPrimaryColor();
      IFontRenderer font = this.getFontRenderer();
      String name = this.getDisplayName();
      boolean flag = !(!this.isOpened() && !this.animation.isPlaying());

      boolean flag2 = flag;
      double d3 = 14.0;
      renderer.drawRectangle(0.0, 0.0, this.getWidth(), this.getHeight(), 1.0F, color.getRGB(), color2.getRGB());
      if (this.isHovered(d, d2) && this.isHeaderHovered(d, d2)) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag3 = flag;
      int n = this.headerColor = ColorUtils.interpolateColor(this.headerColor, flag3 ? color2.darker().getRGB() : color2.getRGB(), 0.3F);
      renderer.drawRectangle(0.0, 0.0, this.getWidth(), 12.0, n);
      font.drawString(name, this.getWidth() / 2.0 - font.getStringWidth(name) / 2.0, 2.0, -1);
      if (flag2) {
         double d4 = this.getHeight() - d3;
         double d5 = this.getContentHeight() - d3;
         this.scrollbar.update();
         this.scrollbar.clamp((Boolean)ClassicTheme.scrollClamp.getValue(), 0.0, d5 - d4);
         double d6 = this.scrollbar.getScrollOffset();
         double d7 = this.getX() + 2.0;
         double d8 = this.getY() + d3 - d6;
         renderer.scissorBox(0.0, d3 - 1.0, this.getWidth(), d4);
         if (d5 > d4 + 0.1) {
            renderer.drawRectangle(
               this.getWidth() - 1.0,
               d3 + this.scrollbar.getRenderOffset(d4, d5),
               1.0,
               this.scrollbar.getRenderHeight(d4, d5),
               Color.WHITE.getRGB()
            );
         }

         ClassicPanelItem classicPanelItem = null;
         pose.pushMatrix();
         pose.translate(2.0F, (float)(d3 - d6));
         Iterator it = this.getVisibleItems().iterator();
         Iterator it2 = it;

         while (it2.hasNext()) {
            ClassicPanelItem classicPanelItem2 = (ClassicPanelItem)it.next();
            boolean flag4 = false;
            if (d8 + classicPanelItem2.getHeight(true) < this.getY() + d3) {
               flag4 = true;
            }

            if (d8 > this.getY() + this.getHeight() + d3) {
               flag4 = true;
            }

            classicPanelItem2.setPosition(d7, d8);
            if (!flag4) {
               classicPanelItem2.render(context, d, d2);
               ClassicPanelItem classicPanelItem3;
               if ((classicPanelItem3 = classicPanelItem2.getHoveredItem(d, d2)) != null) {
                  this.hoveredSubItem = classicPanelItem3;
               }

               if (classicPanelItem2.isOpened()) {
                  if (classicPanelItem2.isHovered(d, d2, true)) {
                     classicPanelItem = classicPanelItem2;
                     this.lastHoveredItem = classicPanelItem2;
                  }
               }
            }

            double d9 = classicPanelItem2.getHeight(true) + 1.0;
            it2 = it;
            pose.translate(0.0F, (float)d9);
            d8 += d9;
         }

         pose.popMatrix();
         renderer.popScissorBox();
         if (classicPanelItem != this.hoveredItem) {
            this.timer.reset();
         }

         int n2 = this.tooltipAlphaColor;
         int n3;
         ClassicPanel classicPanel;
         if (classicPanelItem != null) {
            n3 = new Color(0.0F, 0.0F, 0.0F, ClassicTheme.percentage.getValue()).getRGB();
            classicPanel = this;
         } else {
            n3 = ColorUtils.transparency(Color.BLACK, 0.01F).getRGB();
            classicPanel = this;
         }

         this.tooltipAlphaColor = ColorUtils.interpolateColor(n2, n3, Math.min((float)classicPanel.timer.getTime() / 500.0F, 1.0F));
         if (this.lastHoveredItem != null && (classicPanelItem != null || !this.timer.passed(500.0))) {
            this.showTooltip = true;
         }

         this.hoveredItem = classicPanelItem;
      }
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHeaderHovered(d, d2)) {
         if (n == 0) {
            this.dragging = true;
            this.dragOffsetX = d - this.getX();
            this.dragOffsetY = d2 - this.getY();
            return true;
         }

         if (n == 1) {
            boolean flag = !this.isOpened();

            this.setOpened(flag);
            Animation animation2 = this.animation;
            if (!this.isOpened()) {
               flag = true;
            } else {
               flag = false;
            }

            animation2.setDirection(flag).play();
            return true;
         }
      } else {
         Iterator it = this.getVisibleItems().iterator();

         label40:
         while (true) {
            Iterator it2 = it;

            while (true) {
               if (!it2.hasNext()) {
                  break label40;
               }

               ClassicPanelItem classicPanelItem;
               if (!(classicPanelItem = (ClassicPanelItem)it.next()).isOffscreen()) {
                  if (classicPanelItem.mouseClicked(d, d2, n)) {
                     return true;
                  }
                  break;
               }

               it2 = it;
            }
         }
      }

      return false;
   }

   @Override
   public double getWidth() {
      return 94.0;
   }

   public int getTooltipAlphaColor() {
      return this.tooltipAlphaColor;
   }

   @Override
   public double getHeight() {
      return Math.min(ClassicTheme.height.getValue().intValue(), this.getContentHeight());
   }

   @Override
   public boolean deserialize(JsonElement element) {
      boolean flag;
      JsonObject json;
      if ((flag = super.deserialize(element)) && element instanceof JsonObject && (json = (JsonObject)element).has("opened")) {
         this.setOpened(json.get("opened").getAsBoolean());
      }

      return flag;
   }

   @Override
   public boolean isHovered(double d, double d2) {
      return super.handler.isElementHovered(this, d, d2);
   }

   @Override
   public void sort() {
      super.items.sort(Comparator.comparing(a -> a instanceof FeaturePanelItemBase ? ((FeaturePanelItemBase)a).getFeature().getDisplayName() : null));
   }

   @Override
   public boolean isDragging() {
      return this.dragging;
   }

   static {
      long[] longs = new long[]{8784309577567961182L, -5853688984454037502L};
      DEFAULT_HEADER_COLOR = (int)longs[0];
      DEFAULT_BG_COLOR = (int)longs[1];
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      if (n == 0) {
         this.dragging = false;
      }

      for (Iterator it = this.getVisibleItems().iterator(); it.hasNext(); ) {
         ((ClassicPanelItem)it.next()).mouseReleased(d, d2, n);
      }
   }

   public ClassicPanel(PanelHandlerBase<ClassicPanel> panelHandlerBase, String str) {
      super(panelHandlerBase, str);

      this.animation = new Animation(Easing.BEZIER_CURVE, 300L).play();
      this.scrollbar = new Scrollbar(new Animation(Easing.LINEAR, 300L).play());
      this.opened = true;
      this.dragging = false;
      this.dragOffsetX = 0.0;
      this.dragOffsetY = 0.0;
      this.headerColor = 0;
      this.tooltipAlphaColor = 0;
      this.hoveredSubItem = null;
      this.hoveredItem = null;
      this.lastHoveredItem = null;
      this.showTooltip = false;
      this.timer = new Timer();
   }

   public List<ClassicPanelItem> getVisibleItems() {
      ArrayList<ClassicPanelItem> list;
      (list = new ArrayList<>(this.items)).removeIf(a -> {
         if (!a.isVisible()) {
            return true;
         } else {
            return false;
         }
      });
      return list;
   }

   private double getContentHeight() {
      double d = 0.0;
      if (this.isOpened() || this.animation.isPlaying()) {
         d += 3.0;

         for (Iterator it = this.getVisibleItems().iterator(); it.hasNext(); ) {
            ClassicPanelItem classicPanelItem = (ClassicPanelItem)it.next();
            d += classicPanelItem.getHeight(true) + 1.0;
         }

         if (this.animation.isPlaying()) {
            d *= this.animation.get();
         }
      }

      return 12.0 + d;
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      if (this.isHovered(d, d2)) {
         this.scrollbar.scroll(-d3 * 20.0);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void mouseMoved(double d, double d2) {
      if (this.isDragging()) {
         this.setX(this.snapToScale(d - this.dragOffsetX));
         this.setY(this.snapToScale(d2 - this.dragOffsetY));
      }
   }

   @Override
   public boolean charTyped(char ch) {
      Iterator it = this.getVisibleItems().iterator();

      label21:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            ClassicPanelItem classicPanelItem;
            if (!(classicPanelItem = (ClassicPanelItem)it.next()).isOffscreen()) {
               if (classicPanelItem.charTyped(ch)) {
                  break label21;
               }
               continue label21;
            }
         }

         return false;
      }

      return true;
   }

   public ClassicPanelItem getLastHoveredItem() {
      return this.lastHoveredItem;
   }

   public ClassicPanelItem getHoveredSubItem() {
      return this.hoveredSubItem;
   }

   public Scrollbar getScrollbar() {
      return this.scrollbar;
   }

   public void setOpened(boolean flag) {
      if (this.opened != flag) {
         this.opened = flag;
         boolean flag2 = !this.opened;

         this.animation.setDirection(flag2).play();
      }
   }

   public ClassicPanelItem createPanelItem(IFeature feature) {
      if (feature instanceof Module module) {
         return new ModulePanelItem(this, module);
      } else {
         return feature instanceof HudElement hudElement ? new HudElementPanelItem(this, hudElement) : null;
      }
   }

   private double snapToScale(double d) {
      float f;
      return (f = this.handler.getScale()) <= 0.0F ? d : (float)Math.round(d * f) / f;
   }

   public boolean shouldShowTooltip() {
      return this.showTooltip;
   }

   @Override
   public JsonElement serialize() {
      JsonElement element;
      if ((element = super.serialize()) instanceof JsonObject) {
         ((JsonObject)element).addProperty("opened", this.isOpened());
      }

      return element;
   }

   private boolean isHeaderHovered(double d, double d2) {
      boolean flag = d >= this.getX();

      boolean flag2 = flag;
      if (d <= this.getX() + this.getWidth()) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag3 = flag;
      if (d2 >= this.getY()) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag4 = flag;
      if (d2 <= this.getY() + 12.0) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag5 = flag;
      if (flag2 && flag3 && flag4 && flag5) {
         return true;
      } else {
         return false;
      }
   }
   public org.rusherhack.client.impl.gui.panel.ClassicPanelItem createFeatureItem(org.rusherhack.core.feature.IFeature _a0) { return this.createPanelItem(_a0); }
}
