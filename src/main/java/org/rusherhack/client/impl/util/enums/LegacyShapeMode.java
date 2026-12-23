package org.rusherhack.client.impl.util.enums;

public enum LegacyShapeMode {
   BOX,
   CYLINDER,
   DIAMOND;

   private static final LegacyShapeMode[] $VALUES = $values();

   static {
   }

   private static LegacyShapeMode[] $values() {
      LegacyShapeMode[] legacyShapeModes = new LegacyShapeMode[]{BOX, null, null};
      legacyShapeModes[1] = CYLINDER;
      legacyShapeModes[2] = DIAMOND;
      return legacyShapeModes;
   }
}
