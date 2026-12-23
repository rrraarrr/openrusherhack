package org.rusherhack.client.api.utils;

import org.rusherhack.client.api.Globals;

public final class InputUtils implements Globals {
   public static double getMouseY() {
      return Globals.mc.mouseHandler.ypos() * Globals.mc.getWindow().getGuiScaledHeight() / Globals.mc.getWindow().getScreenHeight();
   }

   public static double getMouseX() {
      return Globals.mc.mouseHandler.xpos() * Globals.mc.getWindow().getGuiScaledWidth() / Globals.mc.getWindow().getScreenWidth();
   }
}
