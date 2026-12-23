package org.rusherhack.client.impl.util;

import java.util.HashMap;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SearchChunkCache {
   public final HashMap<BlockPos, Tuple<VoxelShape, Integer>> blocks = new HashMap<>();
   public final HashSet<Block> blockSet = new HashSet<>();

   SearchChunkCache() {
   }
}
