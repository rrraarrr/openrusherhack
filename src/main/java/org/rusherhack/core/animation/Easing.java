package org.rusherhack.core.animation;

import java.util.function.Function;

public enum Easing implements Function<Double, Double> {
   LINEAR(a -> a),
   EASE_IN(a2 -> 1.0 - Math.cos(a2 * Math.PI / 2.0)),
   EASE_OUT(a3 -> Math.sin(a3 * Math.PI / 2.0)),
   EASE_IN_OUT(a4 -> -(Math.cos(Math.PI * a4) - 1.0) / 2.0),
   BEZIER_CURVE(a5 -> {
      double d = -1.0 + Math.sqrt(-a5 + 1.0);
      return d * d;
   }),
   SINE_PULSE(a6 -> (Math.sin((a6 - 0.5) * Math.PI * 3.0) + 1.0) / 2.0);

   private static final Easing[] $VALUES = $values();
   private final Function<Double, Double> function;

   private static Easing[] $values() {
      Easing[] easings = new Easing[6];
      easings[0] = LINEAR;
      easings[1] = EASE_IN;
      easings[2] = EASE_OUT;
      easings[3] = EASE_IN_OUT;
      easings[4] = BEZIER_CURVE;
      easings[5] = SINE_PULSE;
      return easings;
   }

   Easing(Function<Double, Double> function2) {
      this.function = function2;
   }

   public Double apply(Double d) {
      return this.function.apply(d);
   }

   static {
   }
}
