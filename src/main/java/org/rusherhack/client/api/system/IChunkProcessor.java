package org.rusherhack.client.api.system;

import java.util.HashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;

public interface IChunkProcessor {
   void reloadChunks();

   void registerProcessee(IChunkProcessor$Processee processee);

   void scanChunk(ChunkPos chunkPos, Predicate<BlockState> predicate, Consumer<HashMap<BlockPos, BlockState>> consumer);
}
