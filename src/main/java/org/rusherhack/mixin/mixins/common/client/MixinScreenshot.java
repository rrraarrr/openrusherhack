package org.rusherhack.mixin.mixins.common.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.textures.GpuTexture;
import java.util.function.Consumer;
import net.minecraft.client.Screenshot;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Screenshot.class, priority = 1001)
public class MixinScreenshot {
   @Inject(
      method = "method_68156",
      at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V", shift = Shift.BEFORE),
      cancellable = true,
      require = 0
   )
   private static void preScreenshot(
      CommandEncoder commandEncoder, GpuBuffer gpuBuffer, int n, int n2, int n3, GpuTexture gpuTexture, Consumer consumer, CallbackInfo ci, @Local NativeImage image
   ) {
      MixinHelper.onScreenshot(image, ci);
   }
}
