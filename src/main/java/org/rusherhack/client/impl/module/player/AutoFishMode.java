package org.rusherhack.client.impl.module.player;
public enum AutoFishMode {
   NORMAL,
   PARTICLE,
   SOUND;

   private static final AutoFishMode[] $VALUES = $values();

   static {
   }

   private static AutoFishMode[] $values() {
      AutoFishMode[] autoFishModes = new AutoFishMode[]{NORMAL, null, null};
      autoFishModes[1] = PARTICLE;
      autoFishModes[2] = SOUND;
      return autoFishModes;
   }
}
