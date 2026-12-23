package org.rusherhack.client.impl.module.movement;
public enum BoatFlyMode {
   GLIDE,
   DOWN,
   BOBBLE;

   private static final BoatFlyMode[] $VALUES = $values();

   private static BoatFlyMode[] $values() {
      BoatFlyMode[] boatFlyModes = new BoatFlyMode[]{GLIDE, null, null};
      boatFlyModes[1] = DOWN;
      boatFlyModes[2] = BOBBLE;
      return boatFlyModes;
   }

   static {
   }
}
