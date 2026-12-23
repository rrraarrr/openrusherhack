package org.rusherhack.client.impl.util.enums;

public enum BossStackMode {
   STACK,
   HIDE;

   private static final BossStackMode[] $VALUES = $values();

   static {
   }

   private static BossStackMode[] $values() {
      BossStackMode[] bossStackModes = new BossStackMode[]{STACK, null};
      bossStackModes[1] = HIDE;
      return bossStackModes;
   }
}
