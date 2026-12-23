package org.rusherhack.client.impl.module.combat;
public enum AutoCrystalMode {
   SWITCH,
   SWAP;

   private static final AutoCrystalMode[] $VALUES = $values();

   private static AutoCrystalMode[] $values() {
      AutoCrystalMode[] autoCrystalModes = new AutoCrystalMode[]{SWITCH, null};
      autoCrystalModes[1] = SWAP;
      return autoCrystalModes;
   }

   static {
   }
}
