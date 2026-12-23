package org.rusherhack.mixin.mixins.common.client.gui.screen;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.inventory.ArmorSlot")
public class MixinArmorSlot {
   @Inject(method = "getMaxStackSize", at = @At("HEAD"), cancellable = true)
   public void getMaxStackSize(CallbackInfoReturnable<Integer> cir) {
      MixinHelper.getMaxInventoryArmorSlotStackSize(cir);
   }

   @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
   public void mayPlace(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.mayInteractWithInventoryArmorSlot(cir);
   }

   @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
   public void mayPickup(Player player, CallbackInfoReturnable<Boolean> cir) {
      MixinHelper.mayInteractWithInventoryArmorSlot(cir);
   }
}
