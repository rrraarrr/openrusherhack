package org.rusherhack.client.impl.util.enums;

public enum ParticlePhysicsMode {
   NORMAL,
   REPEL,
   GRAB,
   BUBBLE;

   private static final ParticlePhysicsMode[] $VALUES = $values();

   private static ParticlePhysicsMode[] $values() {
      ParticlePhysicsMode[] particlePhysicsModes = new ParticlePhysicsMode[]{NORMAL, null, null, null};
      particlePhysicsModes[1] = REPEL;
      particlePhysicsModes[2] = GRAB;
      particlePhysicsModes[3] = BUBBLE;
      return particlePhysicsModes;
   }

   static {
   }
}
