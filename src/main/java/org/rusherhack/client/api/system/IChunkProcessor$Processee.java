package org.rusherhack.client.api.system;

import net.minecraft.world.level.ChunkPos;

public interface IChunkProcessor$Processee {
   void process(ChunkPos chunkPos, boolean flag);

   boolean isActive();
}
