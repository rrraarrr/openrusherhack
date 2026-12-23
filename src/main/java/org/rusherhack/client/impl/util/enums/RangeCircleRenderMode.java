package org.rusherhack.client.impl.util.enums;

public enum RangeCircleRenderMode {
   SOLID,
   DYNAMIC;

   private static final RangeCircleRenderMode[] $VALUES = $values();

   private static RangeCircleRenderMode[] $values() {
      RangeCircleRenderMode[] rangeCircleRenderModes = new RangeCircleRenderMode[]{SOLID, null};
      rangeCircleRenderModes[1] = DYNAMIC;
      return rangeCircleRenderModes;
   }

   static {
   }
}
