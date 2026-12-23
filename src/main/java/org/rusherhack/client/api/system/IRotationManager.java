package org.rusherhack.client.api.system;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;

public interface IRotationManager {
   default void updateRotation(BlockPos pos, float f) {
      this.updateRotation(pos, null, f);
   }

   boolean isLookingAt(Entity entity);

   void updateRotation(float f, float f2, float f3);

   void updateRotation(BlockPos pos, Direction dir, float f);

   void updateRotation(Entity entity, float f);

   BlockHitResult getLookRaycast(BlockPos pos);

   boolean isLookingAt(BlockPos pos, Direction dir);

   default void updateRotation(BlockPos pos) {
      this.updateRotation(pos, 180.0F);
   }

   default void updateRotation(Entity entity) {
      this.updateRotation(entity, 180.0F);
   }

   default void updateRotation(float f, float f2) {
      this.updateRotation(f, f2, 180.0F);
   }

   default boolean isLookingAt(BlockHitResult hit, boolean flag) {
      return this.isLookingAt(hit.getBlockPos(), flag ? hit.getDirection() : null);
   }

   default boolean isLookingAt(BlockPos pos) {
      return this.isLookingAt(pos, null);
   }

   default boolean isLookingAt(BlockHitResult hit) {
      return this.isLookingAt(hit, true);
   }

   void updateRotation(BlockHitResult hit, float f);
}
