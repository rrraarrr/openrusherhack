package org.rusherhack.client.impl.module.movement;
public enum AutoWalkMode {
   NORMAL,
   BARITONE;

   private static final AutoWalkMode[] $VALUES = $values();

   static {
   }

   private static AutoWalkMode[] $values() {
      AutoWalkMode[] autoWalkModes = new AutoWalkMode[]{NORMAL, null};
      autoWalkModes[1] = BARITONE;
      return autoWalkModes;
   }
}
