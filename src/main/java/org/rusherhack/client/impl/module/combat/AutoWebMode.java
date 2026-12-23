package org.rusherhack.client.impl.module.combat;
public enum AutoWebMode {
   ACTIVE,
   MACRO;

   private static final AutoWebMode[] $VALUES = $values();

   private static AutoWebMode[] $values() {
      AutoWebMode[] autoWebModes = new AutoWebMode[]{ACTIVE, null};
      autoWebModes[1] = MACRO;
      return autoWebModes;
   }

   static {
   }
}
