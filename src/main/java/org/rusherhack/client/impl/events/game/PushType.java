package org.rusherhack.client.impl.events.game;

public enum PushType {
   ENTITY,
   BLOCK,
   WATER;

   private static final PushType[] $VALUES = $values();

   static {
   }

   private static PushType[] $values() {
      PushType[] pushTypes = new PushType[]{ENTITY, null, null};
      pushTypes[1] = BLOCK;
      pushTypes[2] = WATER;
      return pushTypes;
   }
}
