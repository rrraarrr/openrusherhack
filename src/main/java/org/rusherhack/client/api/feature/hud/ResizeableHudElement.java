package org.rusherhack.client.api.feature.hud;

import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public abstract class ResizeableHudElement extends HudElement {
   private double dragOffsetY;
   private boolean resizing = false;
   private double startScale = 1.0;
   public final NumberSetting<Double> scale;
   private double dragOffsetX = 0.0;

   public ResizeableHudElement(String str) {
      super(str);
      this.dragOffsetY = 0.0;
      this.scale = new NumberSetting<>("Scale", "Size of this hud element", 1.0, 0.25, 4.0).clampMin().incremental(0.01);
      this.registerSettings(new Setting[]{this.scale});
   }

   @Override
   public double getScale() {
      return super.getScale() * this.scale.getValue();
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (n == 0 && this.isHoveredOverIndicator(d, d2)) {
         this.startScale = this.scale.getValue();
         this.dragOffsetX = d - this.getStartX();
         this.dragOffsetY = d2 - this.getStartY();
         this.resizing = true;
         return true;
      } else {
         return super.mouseClicked(d, d2, n);
      }
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      if (this.isResizing() && !this.getAlignment().equals(HudElement$Alignment.TOP_LEFT)) {
         this.correctPosition(this.getAlignment(), HudElement$Alignment.TOP_LEFT);
         super.alignment = HudElement$Alignment.TOP_LEFT;
      }

      super.render(context, d, d2);
   }

   @Override
   public void mouseMoved(double d, double d2) {
      if (this.resizing) {
         double d3 = d - this.getStartX() - this.dragOffsetX;
         double d4 = d2 - this.getStartY() - this.dragOffsetY;
         double d5 = Math.min(d3 / this.getWidth(), d4 / this.getHeight());
         double d6 = Math.max(this.startScale + d5, 0.25);
         this.scale.setValue(d6, true, true);
      }

      super.mouseMoved(d, d2);
   }

   public boolean isHoveredOverIndicator(double d, double d2) {
      double d3 = this.getStartX() + this.getScaledWidth() - 6.0;
      double d4 = this.getStartY() + this.getScaledHeight() - 6.0;
      if (d >= d3 && d <= d3 + 6.0 && d2 >= d4 && d2 <= d4 + 6.0) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean shouldUpdateAlignment() {
      if (super.shouldUpdateAlignment() && !this.isResizing()) {
         return true;
      } else {
         return false;
      }
   }

   public boolean isResizing() {
      return this.resizing;
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      if (this.resizing && n == 0) {
         this.resizing = false;
      }

      super.mouseReleased(d, d2, n);
   }
}
