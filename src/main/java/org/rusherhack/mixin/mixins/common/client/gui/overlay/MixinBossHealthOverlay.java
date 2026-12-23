package org.rusherhack.mixin.mixins.common.client.gui.overlay;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossHealthOverlay.class)
public class MixinBossHealthOverlay {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   public void render(GuiGraphics graphics, CallbackInfo ci) {
      MixinHelper.onRenderOverlay(ci, 6);
   }
}
