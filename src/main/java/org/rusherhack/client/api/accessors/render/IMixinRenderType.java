package org.rusherhack.client.api.accessors.render;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderType.class)
public interface IMixinRenderType {
   @Accessor("state")
   RenderSetup getRenderSetup();
}
