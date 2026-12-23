package org.rusherhack.client.impl.util.enums;

public enum FancyChatMode {
   NHACK,
   CLASSIC,
   DERP,
   BRAILLE,
   MORSE_CODE,
   L33T,
   REVERSE,
   MD5,
   UWU;

   private static final FancyChatMode[] $VALUES = $values();

   static {
   }

   private static FancyChatMode[] $values() {
      FancyChatMode[] fancyChatModes = new FancyChatMode[]{NHACK, null, null, null, null, null, null, null, null};
      fancyChatModes[1] = CLASSIC;
      fancyChatModes[2] = DERP;
      fancyChatModes[3] = BRAILLE;
      fancyChatModes[4] = MORSE_CODE;
      fancyChatModes[5] = L33T;
      fancyChatModes[6] = REVERSE;
      fancyChatModes[7] = MD5;
      fancyChatModes[8] = UWU;
      return fancyChatModes;
   }
}
