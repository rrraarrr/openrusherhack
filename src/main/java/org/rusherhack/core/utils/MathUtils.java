package org.rusherhack.core.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MathUtils {
   public static long clamp(long l, long l2, long l3) {
      if (l < l2) {
         return l2;
      } else {
         return l > l3 ? l3 : l;
      }
   }

   public static int clamp(int n, int n2, int n3) {
      if (n < n2) {
         return n2;
      } else {
         return n > n3 ? n3 : n;
      }
   }

   public static double round(double d, double d2) {
      return Math.round(d / d2) * d2;
   }

   public static double[] calculateIntersection(double[] doubles, double[] doubles2) {
      double d = doubles[3];
      double d2 = d - doubles[1];
      double d3 = doubles[0] - doubles[2];
      double d4 = d2 * doubles[0];
      double d5 = d4 + d3 * doubles[1];
      d = doubles2[3];
      double d6 = d - doubles2[1];
      double d7 = doubles2[0] - doubles2[2];
      d4 = d6 * doubles2[0];
      double d8 = d4 + d7 * doubles2[1];
      double d9 = d2 * d7 - d6 * d3;
      double[] doubles3 = new double[]{(d7 * d5 - d3 * d8) / d9, 0.0};
      doubles3[1] = (d2 * d8 - d6 * d5) / d9;
      return doubles3;
   }

   public static double round(double d, int n) {
      return n < 0 ? d : new BigDecimal(d).setScale(n, RoundingMode.HALF_UP).doubleValue();
   }

   public static double interpolate(double d, double d2, double d3) {
      return d2 + (d - d2) * d3;
   }

   public static double distance(double d, double d2, double d3, double d4, double d5, double d6) {
      d4 = d - d4;
      d2 -= d5;
      d3 -= d6;
      return Math.sqrt(d4 * d4 + d2 * d2 + d3 * d3);
   }

   public static double clamp(double d, double d2, double d3) {
      if (d < d2) {
         return d2;
      } else {
         return d > d3 ? d3 : d;
      }
   }

   public static float hypot(float f, float f2) {
      return (float)Math.sqrt(f * f + f2 * f2);
   }

   public static float clamp(float f, float f2, float f3) {
      if (f < f2) {
         return f2;
      } else {
         return f > f3 ? f3 : f;
      }
   }
}
