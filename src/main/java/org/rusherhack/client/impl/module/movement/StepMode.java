package org.rusherhack.client.impl.module.movement;
public enum StepMode {
   NCP,
   VANILLA;

   private static final StepMode[] $VALUES = $values();

   private static StepMode[] $values() {
      StepMode[] stepModes = new StepMode[]{NCP, null};
      stepModes[1] = VANILLA;
      return stepModes;
   }

   static {
   }
}
