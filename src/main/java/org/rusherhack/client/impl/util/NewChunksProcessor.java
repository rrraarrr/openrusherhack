package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.util.enums.NewChunksMode;
import org.rusherhack.client.impl.module.world.NewChunks;

import java.util.HashMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.system.IChunkProcessor$Processee;

public final class NewChunksProcessor implements IChunkProcessor$Processee {
   @Override
   public boolean isActive() {
      if (NewChunks.INSTANCE != null && NewChunks.INSTANCE.isToggled() && NewChunks.INSTANCE.mode.getValue().equals(NewChunksMode.ORES)) {
         return true;
      } else {
         return false;
      }
   }

   public NewChunksProcessor() {
   }

   @Override
   public void process(ChunkPos chunkPos, boolean flag) {
      RusherHackClient.rusherHackClient.getChunkProcessorImpl().scanChunk(chunkPos, a -> {
         BlockState state = a;
         Block block;
         if (!(block = state.getBlock()).equals(Blocks.COPPER_ORE) && !block.equals(Blocks.ANCIENT_DEBRIS)) {
            return false;
         }

         return true;
      }, a2 -> {
         HashMap map = a2;
         if (!map.isEmpty()) {
            NewChunks.INSTANCE.markNewChunk(chunkPos);
         }
      });
   }
}
