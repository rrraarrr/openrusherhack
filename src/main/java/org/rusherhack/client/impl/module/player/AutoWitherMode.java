package org.rusherhack.client.impl.module.player;
public enum AutoWitherMode {
   VERTICAL,
   HORIZONTAL;

   private static final AutoWitherMode[] $VALUES = $values();

   private static AutoWitherMode[] $values() {
      AutoWitherMode[] autoWitherModes = new AutoWitherMode[]{VERTICAL, null};
      autoWitherModes[1] = HORIZONTAL;
      return autoWitherModes;
   }

   static {
   }
}
