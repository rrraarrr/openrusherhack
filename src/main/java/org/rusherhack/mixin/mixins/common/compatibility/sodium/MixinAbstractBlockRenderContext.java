package org.rusherhack.mixin.mixins.common.compatibility.sodium;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext", remap = false)
public class MixinAbstractBlockRenderContext {
   @Shadow
   protected BlockState state;

   @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true, require = 0)
   private void shouldDrawSide(Direction dir, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.shouldRenderBlockFace(this.state, cir);
   }
}
