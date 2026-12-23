package org.rusherhack.client.impl.events.game;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

public final class EventBlockPlace extends EventBlockBase {
   private final BlockState blockState;
   private final BlockPlaceContext blockPlaceContext;

   public BlockPlaceContext getBlockPlaceContext() {
      return this.blockPlaceContext;
   }

   @Override
   public void setCancelled(boolean flag) {
      throw new UnsupportedOperationException("Not yet implemented");
   }

   public EventBlockPlace(BlockPlaceContext blockPlaceContext2, BlockState state) {
      super(blockPlaceContext2.getClickedPos(), blockPlaceContext2.getClickedFace());
      this.blockPlaceContext = blockPlaceContext2;
      this.blockState = state;
   }

   public BlockState getBlockState() {
      return this.blockState;
   }
}
