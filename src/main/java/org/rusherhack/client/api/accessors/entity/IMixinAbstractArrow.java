package org.rusherhack.client.api.accessors.entity;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractArrow.class)
public interface IMixinAbstractArrow {
   @Invoker("isInGround")
   boolean rh_invokeIsInGround();
}
