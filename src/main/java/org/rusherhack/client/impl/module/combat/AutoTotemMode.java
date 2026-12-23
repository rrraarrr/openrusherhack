package org.rusherhack.client.impl.module.combat;
public enum AutoTotemMode {
   NORMAL,
   HEALTH;

   private static final AutoTotemMode[] $VALUES = $values();

   private static AutoTotemMode[] $values() {
      AutoTotemMode[] autoTotemModes = new AutoTotemMode[]{NORMAL, null};
      autoTotemModes[1] = HEALTH;
      return autoTotemModes;
   }

   static {
   }
}
