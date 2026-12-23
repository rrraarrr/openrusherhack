package org.rusherhack.client.api.ui.window.view;

public enum SimpleView$Alignment {
   LEFT,
   CENTER,
   RIGHT;

   private static final SimpleView$Alignment[] $VALUES = $values();

   private static SimpleView$Alignment[] $values() {
      SimpleView$Alignment[] alignments = new SimpleView$Alignment[]{LEFT, null, null};
      alignments[1] = CENTER;
      alignments[2] = RIGHT;
      return alignments;
   }

   static {
   }
}
