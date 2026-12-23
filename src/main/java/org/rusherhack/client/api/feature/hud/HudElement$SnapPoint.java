package org.rusherhack.client.api.feature.hud;

public enum HudElement$SnapPoint {
   TOP_LEFT(0.0, 0.0),
   TOP_CENTER(0.5, 0.0),
   TOP_RIGHT(1.0, 0.0),
   BOTTOM_LEFT(0.0, 1.0),
   BOTTOM_RIGHT(1.0, 1.0);

   private static final HudElement$SnapPoint[] $VALUES = $values();
   public final double x;
   public final double y;

   static {
   }

   private static HudElement$SnapPoint[] $values() {
      HudElement$SnapPoint[] snapPoints = new HudElement$SnapPoint[]{TOP_LEFT, null, null, null, null};
      snapPoints[1] = TOP_CENTER;
      snapPoints[2] = TOP_RIGHT;
      snapPoints[3] = BOTTOM_LEFT;
      snapPoints[4] = BOTTOM_RIGHT;
      return snapPoints;
   }

   HudElement$SnapPoint(double d, double d2) {
      this.x = d;
      this.y = d2;
   }
}
