package org.rusherhack.client.impl.module.render;
public enum RangeCircleMode {
   FILL,
   OUTLINE,
   LINES;

   private static final RangeCircleMode[] $VALUES = $values();

   static {
   }

   private static RangeCircleMode[] $values() {
      RangeCircleMode[] rangeCircleModes = new RangeCircleMode[]{FILL, null, null};
      rangeCircleModes[1] = OUTLINE;
      rangeCircleModes[2] = LINES;
      return rangeCircleModes;
   }
}
