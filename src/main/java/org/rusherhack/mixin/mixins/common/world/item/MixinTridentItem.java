package org.rusherhack.mixin.mixins.common.world.item;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import org.rusherhack.client.api.accessors.entity.IMixinEntity;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TridentItem.class)
public class MixinTridentItem {
   @Unique
   private boolean rusherhack$oldInWater;

   @Inject(method = "use", at = @At("HEAD"))
   private void preUseTrident(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
      if (player == Minecraft.getInstance().player) {
         this.rusherhack$oldInWater = player.isInWater();
         if (MixinHelper.shouldTridentBoost()) {
            IMixinEntity entity = (IMixinEntity)player;
            entity.setTouchingWater(true);
         }
      }
   }

   @Inject(method = "use", at = @At("RETURN"))
   private void postUseTrident(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
      if (player == Minecraft.getInstance().player) {
         IMixinEntity entity = (IMixinEntity)player;
         entity.setTouchingWater(this.rusherhack$oldInWater);
      }
   }

   @Inject(method = "releaseUsing", at = @At("HEAD"))
   private void preReleaseUsingTrident(ItemStack stack, Level level, LivingEntity living, int n, CallbackInfoReturnable<Boolean> cir) {
      if (living == Minecraft.getInstance().player) {
         this.rusherhack$oldInWater = living.isInWater();
         if (MixinHelper.shouldTridentBoost()) {
            IMixinEntity entity = (IMixinEntity)living;
            entity.setTouchingWater(true);
         }
      }
   }

   @Inject(method = "releaseUsing", at = @At("RETURN"))
   private void postReleaseUsingTrident(ItemStack stack, Level level, LivingEntity living, int n, CallbackInfoReturnable<Boolean> cir) {
      if (living == Minecraft.getInstance().player) {
         IMixinEntity entity = (IMixinEntity)living;
         entity.setTouchingWater(this.rusherhack$oldInWater);
      }
   }

   @ModifyVariable(method = "releaseUsing", at = @At("HEAD"), ordinal = 0, argsOnly = true)
   private int modifyTimeCharged(int n) {
      return MixinHelper.shouldInstantTrident() ? 0 : n;
   }
}
