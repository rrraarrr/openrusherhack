package org.rusherhack.client.impl.module.world;
public enum NewChunksYLevel {
   VOID,
   SKY,
   PLAYER,
   CUSTOM;

   private static final NewChunksYLevel[] $VALUES = $values();

   static {
   }

   private static NewChunksYLevel[] $values() {
      NewChunksYLevel[] newChunksYLevels = new NewChunksYLevel[]{VOID, null, null, null};
      newChunksYLevels[1] = SKY;
      newChunksYLevels[2] = PLAYER;
      newChunksYLevels[3] = CUSTOM;
      return newChunksYLevels;
   }
}
