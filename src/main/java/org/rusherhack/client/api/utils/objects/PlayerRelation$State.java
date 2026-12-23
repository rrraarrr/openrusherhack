package org.rusherhack.client.api.utils.objects;

public enum PlayerRelation$State {
   FRIEND,
   ENEMY,
   NEUTRAL;

   private static final PlayerRelation$State[] $VALUES = $values();

   private static PlayerRelation$State[] $values() {
      PlayerRelation$State[] states = new PlayerRelation$State[]{FRIEND, null, null};
      states[1] = ENEMY;
      states[2] = NEUTRAL;
      return states;
   }

   static {
   }
}
