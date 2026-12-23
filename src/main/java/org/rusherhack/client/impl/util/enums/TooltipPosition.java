package org.rusherhack.client.impl.util.enums;

public enum TooltipPosition {
   ABOVE,
   TOP,
   BOTTOM;

   private static final TooltipPosition[] $VALUES = $values();

   static {
   }

   private static TooltipPosition[] $values() {
      TooltipPosition[] tooltipPositions = new TooltipPosition[]{ABOVE, null, null};
      tooltipPositions[1] = TOP;
      tooltipPositions[2] = BOTTOM;
      return tooltipPositions;
   }
}
