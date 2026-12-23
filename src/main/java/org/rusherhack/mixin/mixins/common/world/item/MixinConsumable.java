package org.rusherhack.mixin.mixins.common.world.item;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Consumable.class)
public class MixinConsumable {
   @WrapWithCondition(
      method = "emitParticlesAndSounds",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;spawnItemParticles(Lnet/minecraft/world/item/ItemStack;I)V")
   )
   private boolean hasConsumeParticles(LivingEntity living, ItemStack stack, int n) {
      return MixinHelper.shouldAddEatEffect();
   }
}
