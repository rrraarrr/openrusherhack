package org.rusherhack.mixin.mixins.common.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.AutoStorageIndexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat.IndexType;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.GuiRenderer.Draw;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiRenderer.class)
public class MixinGuiRenderer {
   @WrapOperation(
      method = "executeDraw",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/RenderPass;setIndexBuffer(Lcom/mojang/blaze3d/buffers/GpuBuffer;Lcom/mojang/blaze3d/vertex/VertexFormat$IndexType;)V"
      )
   )
   private void onExecuteDraw(RenderPass renderPass, GpuBuffer gpuBuffer, IndexType indexType, Operation<Void> operation, @Local(ordinal = 0) Draw draw) {
      Mode mode = draw.mode();
      if (mode != Mode.QUADS) {
         AutoStorageIndexBuffer autoStorageIndexBuffer = RenderSystem.getSequentialBuffer(mode);
         operation.call(new Object[]{renderPass, autoStorageIndexBuffer.getBuffer(draw.indexCount()), autoStorageIndexBuffer.type()});
      } else {
         operation.call(new Object[]{renderPass, gpuBuffer, indexType});
      }
   }
}
