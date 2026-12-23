package org.rusherhack.client.impl.module.misc;
public enum LaggerMode {
   SWAP,
   TEST,
   HAND,
   ARMOR,
   SIGN,
   SWITCH,
   PAYLOAD,
   USE,
   SPRINT,
   BREAK,
   ELYTRA,
   BOAT;

   private static final LaggerMode[] $VALUES = $values();

   static {
   }

   private static LaggerMode[] $values() {
      LaggerMode[] laggerModes = new LaggerMode[]{SWAP, null, null, null, null, null, null, null, null, null, null, null};
      laggerModes[1] = TEST;
      laggerModes[2] = HAND;
      laggerModes[3] = ARMOR;
      laggerModes[4] = SIGN;
      laggerModes[5] = SWITCH;
      laggerModes[6] = PAYLOAD;
      laggerModes[7] = USE;
      laggerModes[8] = SPRINT;
      laggerModes[9] = BREAK;
      laggerModes[10] = ELYTRA;
      laggerModes[11] = BOAT;
      return laggerModes;
   }
}
