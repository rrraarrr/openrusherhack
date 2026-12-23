package org.rusherhack.client.api.feature.hud;

public enum ListHudElement$ColorMode {
   DYNAMIC,
   STATIC;

   private static final ListHudElement$ColorMode[] b = $values();

   private static ListHudElement$ColorMode[] $values() {
      ListHudElement$ColorMode[] colorModes = new ListHudElement$ColorMode[]{DYNAMIC, null};
      colorModes[1] = STATIC;
      return colorModes;
   }

   static {
   }
}
