package org.rusherhack.client.api.accessors.render;

import com.mojang.blaze3d.opengl.GlDevice;
import com.mojang.blaze3d.shaders.ShaderSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GlDevice.class)
public interface IMixinGlDevice {
   @Accessor("defaultShaderSource")
   ShaderSource getDefaultShaderSource();
}
