package org.rusherhack.client.api.render;

import org.rusherhack.core.utils.ColorUtils;

public record DrawMode(boolean flag, int count, boolean flag2, float A, int count2) {
   public DrawMode withFill(int n) {
      return new DrawMode(true, n, this.flag2, this.A, this.count2);
   }

   public static DrawMode outline(int n) {
      float f = n;
      return outline(f, 1);
   }

   public DrawMode withOutline(float f, int n) {
      return new DrawMode(this.flag, this.count, true, f, n);
   }

   public DrawMode withOutline(int n) {
      return this.withOutline(1.0F, n);
   }

   public boolean outline() {
      return this.flag2;
   }

   public int fillColor() {
      return this.count;
   }

   public boolean fill() {
      return this.flag;
   }

   public static DrawMode outline(float f, int n) {
      return new DrawMode(false, 0, true, f, n);
   }

   public int outlineColor() {
      return this.count2;
   }

   public float outlineWidth() {
      return this.A;
   }

   public static DrawMode fill(int n) {
      return new DrawMode(true, n, false, 0.0F, 0);
   }

   public static DrawMode fillAndOutline(int n, float f) {
      return new DrawMode(true, n, true, f, ColorUtils.transparency(n, 1.0F));
   }

   public static DrawMode fillAndOutline(int n, float f, int n2) {
      return new DrawMode(true, n, true, f, n2);
   }
}
