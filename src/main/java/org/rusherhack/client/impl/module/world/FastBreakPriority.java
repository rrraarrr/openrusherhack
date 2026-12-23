package org.rusherhack.client.impl.module.world;
public enum FastBreakPriority {
   NEWEST,
   OLDEST,
   CLOSEST;

   private static final FastBreakPriority[] $VALUES = $values();

   static {
   }

   private static FastBreakPriority[] $values() {
      FastBreakPriority[] fastBreakPrioritys = new FastBreakPriority[]{NEWEST, null, null};
      fastBreakPrioritys[1] = OLDEST;
      fastBreakPrioritys[2] = CLOSEST;
      return fastBreakPrioritys;
   }
}
