package org.rusherhack.client.api.accessors.render;

import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LightTexture.class)
public interface IMixinLightTexture {
   @Accessor("updateLightTexture")
   void setUpdateLightTexture(boolean flag);
}
