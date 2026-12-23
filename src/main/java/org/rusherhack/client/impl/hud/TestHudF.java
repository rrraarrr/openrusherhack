package org.rusherhack.client.impl.hud;
public enum TestHudF {
   ONE,
   TWO,
   THREE;

   private static final TestHudF[] $VALUES = $values();

   private static TestHudF[] $values() {
      TestHudF[] testHudFs = new TestHudF[]{ONE, null, null};
      testHudFs[1] = TWO;
      testHudFs[2] = THREE;
      return testHudFs;
   }

   static {
   }
}
