package org.rusherhack.client.api.accessors.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface IMixinEntity {
   @Accessor("onGround")
   void setOnGround(boolean flag);

   @Accessor
   EntityDimensions getDimensions();

   @Accessor
   Vec3 getStuckSpeedMultiplier();

   @Accessor("stuckSpeedMultiplier")
   void setStuckSpeedMultiplier(Vec3 vec);

   @Accessor("wasTouchingWater")
   void setTouchingWater(boolean flag);

   @Invoker("collide")
   Vec3 callCollide(Vec3 vec);

   @Invoker("getSharedFlag")
   boolean invokeGetSharedFlag(int n);

   @Invoker("setSharedFlag")
   void invokeSetSharedFlag(int n, boolean flag);

   @Invoker("calculateViewVector")
   Vec3 invokeCalculateViewVector(float f, float f2);

   @Invoker("canAddPassenger")
   boolean invokeCanAddPassenger(Entity entity);
}
