package org.rusherhack.client.impl.util.switchmap;

import org.rusherhack.client.api.events.render.EventRenderEntity$ItemFrameParts$Part;
import org.rusherhack.client.impl.events.game.render.RenderOverlayType;

public final class NoRenderSwitchMap {
   public static final int[] ints;
   public static final int[] itemFramePartsInts = new int[EventRenderEntity$ItemFrameParts$Part.values().length];

   static {
      try {
         itemFramePartsInts[EventRenderEntity$ItemFrameParts$Part.ENTITY.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         itemFramePartsInts[EventRenderEntity$ItemFrameParts$Part.ITEM.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      ints = new int[RenderOverlayType.values().length];

      try {
         ints[RenderOverlayType.CROSSHAIR.ordinal()] = 1;
      } catch (NoSuchFieldError e3) {
      }

      try {
         ints[RenderOverlayType.BOSS_HEALTH.ordinal()] = 2;
      } catch (NoSuchFieldError e4) {
      }

      try {
         ints[RenderOverlayType.POTION_EFFECTS.ordinal()] = 3;
      } catch (NoSuchFieldError e5) {
      }

      try {
         ints[RenderOverlayType.POTION_EFFECTS_INVENTORY.ordinal()] = 4;
      } catch (NoSuchFieldError e6) {
      }

      try {
         ints[RenderOverlayType.SCOREBOARD.ordinal()] = 5;
      } catch (NoSuchFieldError e7) {
      }

      try {
         ints[RenderOverlayType.TOAST_NOTIFICATION.ordinal()] = 6;
      } catch (NoSuchFieldError e8) {
      }
   }
}
