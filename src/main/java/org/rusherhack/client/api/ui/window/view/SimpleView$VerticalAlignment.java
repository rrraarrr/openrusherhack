package org.rusherhack.client.api.ui.window.view;

public enum SimpleView$VerticalAlignment {
   TOP,
   CENTER,
   BOTTOM;

   private static final SimpleView$VerticalAlignment[] $VALUES = $values();

   private static SimpleView$VerticalAlignment[] $values() {
      SimpleView$VerticalAlignment[] verticalAlignments = new SimpleView$VerticalAlignment[]{TOP, null, null};
      verticalAlignments[1] = CENTER;
      verticalAlignments[2] = BOTTOM;
      return verticalAlignments;
   }

   static {
   }
}
