package org.rusherhack.client.impl.module.combat;
public enum AutoEXPMode {
   MACRO,
   AUTO;

   private static final AutoEXPMode[] $VALUES = $values();

   private static AutoEXPMode[] $values() {
      AutoEXPMode[] autoEXPModes = new AutoEXPMode[]{MACRO, null};
      autoEXPModes[1] = AUTO;
      return autoEXPModes;
   }

   static {
   }
}
