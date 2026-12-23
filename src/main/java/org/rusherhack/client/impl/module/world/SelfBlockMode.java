package org.rusherhack.client.impl.module.world;
public enum SelfBlockMode {
   NORMAL,
   INSTANT;

   private static final SelfBlockMode[] $VALUES = $values();

   private static SelfBlockMode[] $values() {
      SelfBlockMode[] selfBlockModes = new SelfBlockMode[]{NORMAL, null};
      selfBlockModes[1] = INSTANT;
      return selfBlockModes;
   }

   static {
   }
}
