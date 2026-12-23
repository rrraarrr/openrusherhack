package org.rusherhack.mixin.mixins.common.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.HumanoidArm;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class MixinItemInHandRenderer {
   @WrapMethod(method = "renderHandsWithItems")
   private void onRenderHandsWithItems(float f, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LocalPlayer player, int n, Operation<Void> operation) {
      CallbackInfo ci = new CallbackInfo("rusherhack.renderhands", true);
      SubmitNodeCollector submitNodeCollector2 = MixinHelper.onRenderHands(f, poseStack, submitNodeCollector, player, n, ci, -1);
      if (!ci.isCancelled()) {
         operation.call(new Object[]{f, poseStack, submitNodeCollector2, player, n});
         MixinHelper.onRenderHands(f, poseStack, submitNodeCollector2, player, n, ci, 1);
      }
   }

   @Inject(method = "applyItemArmTransform", at = @At("RETURN"))
   private void onApplyItemTransforms(PoseStack poseStack, HumanoidArm humanoidArm, float f, CallbackInfo ci) {
      MixinHelper.onApplyItemTransforms(poseStack, humanoidArm, false, ci);
   }

   @Inject(
      method = "renderPlayerArm",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;getPlayerRenderer(Lnet/minecraft/client/player/AbstractClientPlayer;)Lnet/minecraft/client/renderer/entity/player/AvatarRenderer;",
         shift = Shift.BEFORE
      )
   )
   private void onApplyArmTransforms(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, float f, float f2, HumanoidArm humanoidArm, CallbackInfo ci) {
      MixinHelper.onApplyItemTransforms(poseStack, humanoidArm, true, ci);
   }
}
