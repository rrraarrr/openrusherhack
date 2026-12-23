package org.rusherhack.client.impl.util.enums;

public enum DockSide {
   LEFT,
   RIGHT,
   BOTTOM,
   TOP;

   private static final DockSide[] $VALUES = $values();

   private static DockSide[] $values() {
      DockSide[] dockSides = new DockSide[]{LEFT, null, null, null};
      dockSides[1] = RIGHT;
      dockSides[2] = BOTTOM;
      dockSides[3] = TOP;
      return dockSides;
   }

   static {
   }
}
