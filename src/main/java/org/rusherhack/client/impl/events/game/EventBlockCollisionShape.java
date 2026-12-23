package org.rusherhack.client.impl.events.game;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventBlockCollisionShape extends EventCancellable {
   private final BlockPos blockPos;
   private final BlockState blockState;
   private VoxelShape voxelShape;
   private final CollisionContext collisionContext;

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public CollisionContext getCollisionContext() {
      return this.collisionContext;
   }

   public EventBlockCollisionShape(BlockPos pos, BlockState state, CollisionContext collisionContext2, VoxelShape shape) {
      this.blockPos = pos;
      this.blockState = state;
      this.collisionContext = collisionContext2;
      this.voxelShape = shape;
   }

   public BlockState getBlockState() {
      return this.blockState;
   }

   public void setVoxelShape(VoxelShape shape) {
      this.voxelShape = shape;
   }

   public VoxelShape getVoxelShape() {
      return this.voxelShape;
   }
}
