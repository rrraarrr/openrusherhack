package org.rusherhack.client.impl.module.render;
public enum ZoomUsage {
   HOLD,
   TOGGLE;

   private static final ZoomUsage[] $VALUES = $values();

   static {
   }

   private static ZoomUsage[] $values() {
      ZoomUsage[] zoomUsages = new ZoomUsage[]{HOLD, null};
      zoomUsages[1] = TOGGLE;
      return zoomUsages;
   }
}
