package org.rusherhack.client.impl.events.game.render;

public enum RenderOverlayType {
   TEXTURE(0),
   PORTAL(1),
   SCREEN_EFFECT(2),
   POTION_EFFECTS(3),
   SCOREBOARD(4),
   CROSSHAIR(5),
   BOSS_HEALTH(6),
   TOAST_NOTIFICATION(7),
   POTION_EFFECTS_INVENTORY(8);

   private static final RenderOverlayType[] $VALUES = $values();
   private final int id;

   public static RenderOverlayType byId(int n) {
      RenderOverlayType[] renderOverlayTypes;
      int n2 = (renderOverlayTypes = values()).length;

      for (int i = 0; i < n2; i++) {
         RenderOverlayType renderOverlayType;
         if ((renderOverlayType = renderOverlayTypes[i]).id == n) {
            return renderOverlayType;
         }
      }

      return null;
   }

   RenderOverlayType(int n) {
      this.id = n;
   }

   private static RenderOverlayType[] $values() {
      RenderOverlayType[] renderOverlayTypes = new RenderOverlayType[]{TEXTURE, null, null, null, null, null, null, null, null};
      renderOverlayTypes[1] = PORTAL;
      renderOverlayTypes[2] = SCREEN_EFFECT;
      renderOverlayTypes[3] = POTION_EFFECTS;
      renderOverlayTypes[4] = SCOREBOARD;
      renderOverlayTypes[5] = CROSSHAIR;
      renderOverlayTypes[6] = BOSS_HEALTH;
      renderOverlayTypes[7] = TOAST_NOTIFICATION;
      renderOverlayTypes[8] = POTION_EFFECTS_INVENTORY;
      return renderOverlayTypes;
   }

   static {
   }
}
