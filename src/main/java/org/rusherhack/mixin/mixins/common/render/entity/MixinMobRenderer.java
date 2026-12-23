package org.rusherhack.mixin.mixins.common.render.entity;

import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.world.entity.Mob;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobRenderer.class)
public class MixinMobRenderer {
   @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/Mob;D)Z", at = @At("RETURN"), cancellable = true)
   private void shouldShowName(Mob mob, double d, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.shouldShowEntityNametag(mob, cir);
   }
}
