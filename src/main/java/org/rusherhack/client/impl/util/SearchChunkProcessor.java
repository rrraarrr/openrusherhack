package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.module.render.Search;

import java.util.stream.Collectors;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.system.IChunkProcessor$Processee;
import org.rusherhack.client.api.utils.ChatUtils;

public final class SearchChunkProcessor implements IChunkProcessor$Processee {
   public SearchChunkProcessor() {
   }

   @Override
   public boolean isActive() {
      if (Search.INSTANCE != null && Search.INSTANCE.isToggled() && Search.INSTANCE.searchBlockListSetting.isToggled()) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void process(ChunkPos chunkPos, boolean flag) {
      RusherHackClient.rusherHackClient
         .getChunkProcessorImpl()
         .scanChunk(
            chunkPos,
            a -> {
               if (!Search.INSTANCE.searchBlockListSetting.contains(a.getBlock())
                  && (!(Boolean)Search.INSTANCE.illegalBedrock.getValue() || !a.getBlock().equals(Blocks.BEDROCK))
                  && (!(Boolean)Search.INSTANCE.activatedSpawners.getValue() || !a.getBlock().equals(Blocks.SPAWNER))) {
                  return false;
               }

               return true;
            },
            a2 -> {
               Search.INSTANCE.chunkPosMap.remove(chunkPos);
               SearchChunkCache searchChunkCache = new SearchChunkCache();
               a2.forEach(
                  (a3, b) -> {
                     Block block = b.getBlock();
                     if (Search.INSTANCE.isTargetBlock(a3, block)) {
                        VoxelShape shape = block instanceof LiquidBlock
                           ? b.getFluidState().getShape(Globals.mc.level, a3)
                           : b.getShape(Globals.mc.level, a3);
                        searchChunkCache.blocks.put(a3, new Tuple<>(shape, Search.INSTANCE.searchBlockListSetting.getBlockColor(block)));
                        searchChunkCache.blockSet.add(block);
                     }
                  }
               );
               if (!searchChunkCache.blocks.isEmpty()) {
                  Search.INSTANCE.chunkPosMap.put(chunkPos, searchChunkCache);
                  if (!flag) {
                     if ((Boolean)Search.INSTANCE.alert2.getValue()) {
                        String str = searchChunkCache.blockSet.stream().map(a4 -> a4.getName().getString()).collect(Collectors.joining(", "));
                        ChatUtils.print("Search has found " + searchChunkCache.blocks.size() + " blocks: " + str);
                     }

                     if ((Boolean)Search.INSTANCE.sound3.getValue()) {
                        Search.INSTANCE.pendingSound = true;
                     }
                  }
               }

               if ((Boolean)Search.INSTANCE.booleanSetting.getValue()) {
                  ChatUtils.print("chunk " + chunkPos + " has " + searchChunkCache.blocks.size() + " blocks");
               }
            }
         );
   }
}
