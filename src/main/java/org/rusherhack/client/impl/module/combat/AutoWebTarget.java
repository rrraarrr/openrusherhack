package org.rusherhack.client.impl.module.combat;
public enum AutoWebTarget {
   PLAYERS,
   HOLES,
   SELF;

   private static final AutoWebTarget[] $VALUES = $values();

   private static AutoWebTarget[] $values() {
      AutoWebTarget[] autoWebTargets = new AutoWebTarget[]{PLAYERS, null, null};
      autoWebTargets[1] = HOLES;
      autoWebTargets[2] = SELF;
      return autoWebTargets;
   }

   static {
   }
}
