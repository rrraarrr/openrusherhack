package org.rusherhack.client.api.accessors.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRenderer.class)
public interface IMixinGameRenderer {
   @Accessor("renderBlockOutline")
   void setRenderBlockOutline(boolean flag);

   @Accessor("fogRenderer")
   FogRenderer getFogRenderer();

   @Accessor("guiRenderer")
   GuiRenderer getGuiRenderer();

   @Invoker("bobView")
   void invokeBobView(PoseStack poseStack, float f);

   @Invoker("getFov")
   float invokeGetFov(Camera camera, float f, boolean flag);
}
