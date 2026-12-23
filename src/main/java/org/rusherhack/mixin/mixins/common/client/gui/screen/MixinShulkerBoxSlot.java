package org.rusherhack.mixin.mixins.common.client.gui.screen;

import net.minecraft.world.inventory.ShulkerBoxSlot;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShulkerBoxSlot.class)
public class MixinShulkerBoxSlot {
   @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
   public void mayPlace(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.mayPlaceInShulkerSlot(cir);
   }
}
