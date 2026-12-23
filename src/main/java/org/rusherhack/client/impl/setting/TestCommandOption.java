package org.rusherhack.client.impl.setting;

public enum TestCommandOption {
   ONE,
   TWO,
   THREE;

   private static final TestCommandOption[] $VALUES = $values();

   private static TestCommandOption[] $values() {
      TestCommandOption[] testCommandOptions = new TestCommandOption[]{ONE, null, null};
      testCommandOptions[1] = TWO;
      testCommandOptions[2] = THREE;
      return testCommandOptions;
   }

   static {
   }
}
