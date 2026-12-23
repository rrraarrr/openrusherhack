package org.rusherhack.client.impl.module.movement;
public enum VelocityP {
   VANILLA,
   GRIM,
   NEW_GRIM,
   JUMP;

   private static final VelocityP[] $VALUES = $values();

   static {
   }

   private static VelocityP[] $values() {
      VelocityP[] velocityPs = new VelocityP[]{VANILLA, null, null, null};
      velocityPs[1] = GRIM;
      velocityPs[2] = NEW_GRIM;
      velocityPs[3] = JUMP;
      return velocityPs;
   }
}
