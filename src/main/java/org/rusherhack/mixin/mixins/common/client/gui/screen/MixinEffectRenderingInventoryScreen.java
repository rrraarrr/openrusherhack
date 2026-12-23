package org.rusherhack.mixin.mixins.common.client.gui.screen;

import java.util.Collection;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.world.effect.MobEffectInstance;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EffectsInInventory.class)
public class MixinEffectRenderingInventoryScreen {
   @Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
   private void onRenderInventoryEffects(
      GuiGraphics graphics, Collection<MobEffectInstance> collection, int n, int n2, int n3, int n4, int n5, CallbackInfo ci
   ) {
      MixinHelper.onRenderOverlay(ci, 8);
   }
}
