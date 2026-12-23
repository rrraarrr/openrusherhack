package org.rusherhack.client.api.utils.objects;

import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.utils.MathUtils;

public final class Scrollbar {
   private double targetOffset;
   private final Animation animation;
   private double scrollOffset = 0.0;

   public double getRenderHeight(double d, double d2, double d3) {
      d /= d2;
      return d3 * d;
   }

   public void scroll(double d) {
      this.scroll(d, true);
   }

   public Scrollbar(Animation animation2) {
      this.targetOffset = 0.0;
      this.animation = animation2;
   }

   public void scroll(double d, boolean flag) {
      if (flag) {
         this.targetOffset += d;
         this.animation.restart().play();
      } else {
         this.scrollOffset += d;
         this.targetOffset = this.scrollOffset;
      }
   }

   public double getScrollOffset() {
      return this.scrollOffset;
   }

   public void update() {
      this.scrollOffset = MathUtils.interpolate(this.targetOffset, this.scrollOffset, this.animation.get());
   }

   public void clamp(boolean flag, double d, double d2) {
      double d3 = MathUtils.clamp(this.targetOffset, d, d2);
      if (flag) {
         this.targetOffset = d3;
         this.scrollOffset = MathUtils.clamp(this.scrollOffset, d, d2);
      } else {
         this.targetOffset = MathUtils.interpolate(d3, this.targetOffset, 0.15);
      }
   }

   public void setScrollOffset(double d) {
      this.targetOffset = d;
   }

   public double getRenderOffset(double d, double d2) {
      return this.getRenderOffset(d, d2, d);
   }

   public double getRenderHeight(double d, double d2) {
      return this.getRenderHeight(d, d2, d);
   }

   public double getRenderOffset(double d, double d2, double d3) {
      d2 = d / d2;
      d2 = this.scrollOffset * d2;
      d = d3 / d;
      return d2 * d;
   }
}
