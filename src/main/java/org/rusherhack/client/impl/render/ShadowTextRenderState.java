package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import org.joml.Matrix3x2f;

public record ShadowTextRenderState(
   RenderPipeline pipeline, TextureSetup textureSetup, ScreenRectangle rect, ScreenRectangle rect2, Matrix3x2f matrix3x2f, int count, int count2, List<PositionedGlyph> list
) implements GuiElementRenderState {
   public int getCount() {
      return this.count;
   }

   @Override
   public ScreenRectangle bounds() {
      return this.rect2;
   }

   @Override
   public ScreenRectangle scissorArea() {
      return this.rect;
   }

   @Override
   public void buildVertices(VertexConsumer consumer) {
      Iterator it = this.list.iterator();

      while (it.hasNext()) {
         PositionedGlyph positionedGlyph;
         PositionedGlyph positionedGlyph2 = positionedGlyph = (PositionedGlyph)it.next();
         GlyphRenderData glyphRenderData = positionedGlyph2.getGlyphRenderData();
         float f = (float)(positionedGlyph2.getAmount() + glyphRenderData.getAmount());
         float f2 = (float)(positionedGlyph2.getAmount2() + glyphRenderData.getAmount2());
         float f3 = (float)(f + glyphRenderData.getAmount3());
         float f4 = (float)(f2 + glyphRenderData.getAmount4());
         float f5 = (glyphRenderData.getCount() + 0.5F) / this.count;
         float f6 = (glyphRenderData.getCount2() + 0.5F) / this.count2;
         float f7 = (glyphRenderData.getCount() + glyphRenderData.getCount3() - 0.5F) / this.count;
         float f8 = (glyphRenderData.getCount2() + glyphRenderData.getCount4() - 0.5F) / this.count2;
         consumer.addVertexWith2DPose(this.matrix3x2f, f, f2).setUv(f5, f6).setColor(positionedGlyph.getCount());
         consumer.addVertexWith2DPose(this.matrix3x2f, f, f4).setUv(f5, f8).setColor(positionedGlyph.getCount());
         consumer.addVertexWith2DPose(this.matrix3x2f, f3, f4).setUv(f7, f8).setColor(positionedGlyph.getCount());
         consumer.addVertexWith2DPose(this.matrix3x2f, f3, f2).setUv(f7, f6).setColor(positionedGlyph.getCount());
      }
   }

   public Matrix3x2f getMatrix3x2f() {
      return this.matrix3x2f;
   }

   public int getCount2() {
      return this.count2;
   }

   @Override
   public RenderPipeline pipeline() {
      return this.pipeline;
   }

   @Override
   public TextureSetup textureSetup() {
      return this.textureSetup;
   }

   public List<PositionedGlyph> getList() {
      return this.list;
   }
}
