package org.rusherhack.client.api.ui.window;

public enum WindowHandlerBase$WindowSide {
   LEFT,
   TOP,
   RIGHT,
   BOTTOM;

   private static final WindowHandlerBase$WindowSide[] $VALUES = $values();

   static {
   }

   private static WindowHandlerBase$WindowSide[] $values() {
      WindowHandlerBase$WindowSide[] windowSides = new WindowHandlerBase$WindowSide[]{LEFT, null, null, null};
      windowSides[1] = TOP;
      windowSides[2] = RIGHT;
      windowSides[3] = BOTTOM;
      return windowSides;
   }
}
