package org.rusherhack.client.impl.util.switchmap;

import org.rusherhack.client.api.feature.hud.HudElement$Alignment;
import org.rusherhack.client.api.feature.hud.HudElement$SnapPoint;

public final class HudEditorHandlerSwitchMap {
   public static final int[] ints = new int[HudElement$SnapPoint.values().length];
   public static final int[] ints2;

   static {
      try {
         ints[HudElement$SnapPoint.TOP_CENTER.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[HudElement$SnapPoint.TOP_RIGHT.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[HudElement$SnapPoint.BOTTOM_LEFT.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }

      try {
         ints[HudElement$SnapPoint.BOTTOM_RIGHT.ordinal()] = 4;
      } catch (NoSuchFieldError e4) {
      }

      ints2 = new int[HudElement$Alignment.values().length];

      try {
         ints2[HudElement$Alignment.TOP_LEFT.ordinal()] = 1;
      } catch (NoSuchFieldError e5) {
      }

      try {
         ints2[HudElement$Alignment.BOTTOM_LEFT.ordinal()] = 2;
      } catch (NoSuchFieldError e6) {
      }

      try {
         ints2[HudElement$Alignment.TOP_RIGHT.ordinal()] = 3;
      } catch (NoSuchFieldError e7) {
      }

      try {
         ints2[HudElement$Alignment.BOTTOM_RIGHT.ordinal()] = 4;
      } catch (NoSuchFieldError e8) {
      }

      try {
         ints2[HudElement$Alignment.TOP_CENTER.ordinal()] = 5;
      } catch (NoSuchFieldError e9) {
      }
   }
}
