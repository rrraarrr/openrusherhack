package org.rusherhack.client.impl.util.enums;

public enum MovementMode {
   STRAFE,
   ON_GROUND,
   GROUND_STRAFE,
   VANILLA,
   ENTITY;

   private static final MovementMode[] $VALUES = $values();

   static {
   }

   private static MovementMode[] $values() {
      MovementMode[] movementModes = new MovementMode[]{STRAFE, null, null, null, null};
      movementModes[1] = ON_GROUND;
      movementModes[2] = GROUND_STRAFE;
      movementModes[3] = VANILLA;
      movementModes[4] = ENTITY;
      return movementModes;
   }
}
