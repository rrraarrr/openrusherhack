package org.rusherhack.client.impl.module.combat;
public enum HoleFillerG {
   VANILLA,
   SEQUENTIAL;

   private static final HoleFillerG[] $VALUES = $values();

   private static HoleFillerG[] $values() {
      HoleFillerG[] holeFillerGs = new HoleFillerG[]{VANILLA, null};
      holeFillerGs[1] = SEQUENTIAL;
      return holeFillerGs;
   }

   static {
   }
}
