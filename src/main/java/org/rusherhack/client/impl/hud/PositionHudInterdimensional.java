package org.rusherhack.client.impl.hud;
public enum PositionHudInterdimensional {
   OFF,
   SEPARATED,
   COMBINED,
   DIFFERENTIATE;

   private static final PositionHudInterdimensional[] $VALUES = $values();

   private static PositionHudInterdimensional[] $values() {
      PositionHudInterdimensional[] positionHudInterdimensionals = new PositionHudInterdimensional[]{OFF, null, null, null};
      positionHudInterdimensionals[1] = SEPARATED;
      positionHudInterdimensionals[2] = COMBINED;
      positionHudInterdimensionals[3] = DIFFERENTIATE;
      return positionHudInterdimensionals;
   }

   static {
   }
}
