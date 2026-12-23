package org.rusherhack.client.impl.util.enums;

public enum NewChunksMode {
   PALETTE,
   ORES,
   LIQUID_MOTION;

   private static final NewChunksMode[] $VALUES = $values();

   static {
   }

   private static NewChunksMode[] $values() {
      NewChunksMode[] newChunksModes = new NewChunksMode[]{PALETTE, null, null};
      newChunksModes[1] = ORES;
      newChunksModes[2] = LIQUID_MOTION;
      return newChunksModes;
   }
}
