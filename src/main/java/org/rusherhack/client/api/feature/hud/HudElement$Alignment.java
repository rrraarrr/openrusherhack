package org.rusherhack.client.api.feature.hud;

public enum HudElement$Alignment {
   TOP_LEFT,
   TOP_CENTER,
   TOP_RIGHT,
   BOTTOM_LEFT,
   BOTTOM_RIGHT;

   private static final HudElement$Alignment[] $VALUES = $values();

   static {
   }

   private static HudElement$Alignment[] $values() {
      HudElement$Alignment[] alignments = new HudElement$Alignment[]{TOP_LEFT, null, null, null, null};
      alignments[1] = TOP_CENTER;
      alignments[2] = TOP_RIGHT;
      alignments[3] = BOTTOM_LEFT;
      alignments[4] = BOTTOM_RIGHT;
      return alignments;
   }
}
