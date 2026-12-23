package org.rusherhack.client.impl.module.render;
public enum FreeLookUsage {
   HOLD,
   TOGGLE;

   private static final FreeLookUsage[] $VALUES = $values();

   private static FreeLookUsage[] $values() {
      FreeLookUsage[] freeLookUsages = new FreeLookUsage[]{HOLD, null};
      freeLookUsages[1] = TOGGLE;
      return freeLookUsages;
   }

   static {
   }
}
