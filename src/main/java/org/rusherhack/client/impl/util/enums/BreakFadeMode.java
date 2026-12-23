package org.rusherhack.client.impl.util.enums;

public enum BreakFadeMode {
   STATIC,
   IN,
   OUT,
   IN_OUT;

   private static final BreakFadeMode[] $VALUES = $values();

   static {
   }

   private static BreakFadeMode[] $values() {
      BreakFadeMode[] breakFadeModes = new BreakFadeMode[]{STATIC, null, null, null};
      breakFadeModes[1] = IN;
      breakFadeModes[2] = OUT;
      breakFadeModes[3] = IN_OUT;
      return breakFadeModes;
   }
}
