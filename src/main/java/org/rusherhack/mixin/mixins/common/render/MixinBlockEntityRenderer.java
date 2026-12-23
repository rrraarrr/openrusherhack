package org.rusherhack.mixin.mixins.common.render;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEntityRenderer.class)
public interface MixinBlockEntityRenderer {
   @ModifyReturnValue(method = "getViewDistance", at = @At("RETURN"))
   private int modifyViewDistance(int n) {
      return MixinHelper.getBlockEntityViewDistance(n);
   }

   @ModifyReturnValue(method = "shouldRenderOffScreen", at = @At("RETURN"))
   private boolean thankYouMojang(boolean flag) {
      return true;
   }
}
