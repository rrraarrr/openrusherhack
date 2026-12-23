package org.rusherhack.client.api.accessors.world;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClipContext.class)
public interface IMixinClipContext {
   @Accessor("block")
   Block getBlock();

   @Accessor("fluid")
   Fluid getFluid();

   @Accessor("collisionContext")
   CollisionContext getCollisionContext();
}
