package org.rusherhack.client.impl.module.combat;
public enum BowSpamBowBomb {
   OFF,
   DOWN,
   HORIZONTAL;

   private static final BowSpamBowBomb[] $VALUES = $values();

   private static BowSpamBowBomb[] $values() {
      BowSpamBowBomb[] bowSpamBowBombs = new BowSpamBowBomb[]{OFF, null, null};
      bowSpamBowBombs[1] = DOWN;
      bowSpamBowBombs[2] = HORIZONTAL;
      return bowSpamBowBombs;
   }

   static {
   }
}
