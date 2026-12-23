package org.rusherhack.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.api.system.IInteractions;

public final class InteractionsImpl implements IInteractions {
   public static final InteractionsImpl interactionsImpl = new InteractionsImpl();

   @Nullable
   @Override
   public BlockHitResult getBlockHitResult(BlockPos pos, boolean flag, boolean flag2, double d) {
      return InteractionHelper.getInteractBlockHit(pos, flag, flag2, d);
   }

   @Override
   public boolean useBlock(BlockPos pos, InteractionHand hand, boolean flag, boolean flag2) {
      return InteractionHelper.interactBlock(pos, hand, flag, flag2);
   }

   @Nullable
   @Override
   public BlockHitResult getBlockPlaceHitResult(BlockPos pos, boolean flag, boolean flag2, double d) {
      return InteractionHelper.getPlaceBlockHit(pos, flag, flag2, d);
   }

   private InteractionsImpl() {
   }

   @Override
   public boolean placeBlock(BlockPos pos, InteractionHand hand, boolean flag) {
      return InteractionHelper.placeBlock(pos, hand, true, flag);
   }

   @Override
   public boolean useEntity(Entity entity, InteractionHand hand) {
      return InteractionHelper.interactEntity(entity, hand);
   }

   @Override
   public boolean useBlock(BlockHitResult hit, InteractionHand hand, boolean flag) {
      return InteractionHelper.placeBlock(hit, hand, flag);
   }
}
