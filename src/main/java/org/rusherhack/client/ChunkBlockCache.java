package org.rusherhack.client;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;

public final class ChunkBlockCache {
   public ChunkAccess chunkAccess;
   public int chunkX = Integer.MIN_VALUE;
   public Level level;
   public int sectionIndex;
   public int chunkZ = Integer.MIN_VALUE;
   public LevelChunkSection levelChunkSection;

   ChunkBlockCache() {
      this.sectionIndex = Integer.MIN_VALUE;
   }
}
