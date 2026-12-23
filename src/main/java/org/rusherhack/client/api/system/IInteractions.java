package org.rusherhack.client.api.system;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public interface IInteractions {
   boolean useBlock(BlockPos pos, InteractionHand hand, boolean flag, boolean flag2);

   @Nullable
   BlockHitResult getBlockHitResult(BlockPos pos, boolean flag, boolean flag2, double d);

   boolean useBlock(BlockHitResult hit, InteractionHand hand, boolean flag);

   boolean placeBlock(BlockPos pos, InteractionHand hand, boolean flag);

   boolean useEntity(Entity entity, InteractionHand hand);

   @Nullable
   BlockHitResult getBlockPlaceHitResult(BlockPos pos, boolean flag, boolean flag2, double d);
}
