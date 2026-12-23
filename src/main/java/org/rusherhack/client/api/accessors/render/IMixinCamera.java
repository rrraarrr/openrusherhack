package org.rusherhack.client.api.accessors.render;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Camera.class)
public interface IMixinCamera {
   @Invoker("setPosition")
   void invokeSetPosition(double d, double d2, double d3);

   @Invoker("setRotation")
   void invokeSetRotation(float f, float f2);
}
