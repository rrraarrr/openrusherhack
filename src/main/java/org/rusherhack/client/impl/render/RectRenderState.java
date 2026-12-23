package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import org.rusherhack.client.api.accessors.render.IMixinGuiGraphics;

public record RectRenderState(RenderPipeline pipeline, TextureSetup textureSetup, ScreenRectangle rect, ScreenRectangle rect2, Consumer<VertexConsumer> consumer)
   implements GuiElementRenderState {
   public RectRenderState(RenderPipeline renderPipeline, TextureSetup textureSetup2, GuiGraphics graphics, ScreenRectangle screenRectangle, Consumer<VertexConsumer> consumer2) {
      this(renderPipeline, textureSetup2, ((IMixinGuiGraphics)graphics).getScissorStack().peek(), screenRectangle, consumer2);
   }

   @Override
   public RenderPipeline pipeline() {
      return this.pipeline;
   }

   @Override
   public void buildVertices(VertexConsumer consumer2) {
      this.consumer.accept(consumer2);
   }

   @Override
   public ScreenRectangle scissorArea() {
      return this.rect;
   }

   @Override
   public ScreenRectangle bounds() {
      return this.rect2;
   }

   public Consumer<VertexConsumer> getConsumer() {
      return this.consumer;
   }

   @Override
   public TextureSetup textureSetup() {
      return this.textureSetup;
   }
}
