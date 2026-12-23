package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Iterator;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import org.joml.Matrix3x2f;

public record TextRenderState(
   RenderPipeline pipeline,
   TextureSetup textureSetup,
   ScreenRectangle rect,
   ScreenRectangle rect2,
   Matrix3x2f matrix3x2f,
   TextLineRenderData textLineRenderData,
   float value,
   float value2,
   int count,
   boolean flag,
   float value3,
   float value4,
   int count2,
   int count3,
   int count4
) implements GuiElementRenderState {
   public TextLineRenderData getTextLineRenderData() {
      return this.textLineRenderData;
   }

   @Override
   public ScreenRectangle scissorArea() {
      return this.rect;
   }

   public Matrix3x2f getMatrix3x2f() {
      return this.matrix3x2f;
   }

   public int getCount3() {
      return this.count3;
   }

   public float getValue2() {
      return this.value2;
   }

   public float getValue3() {
      return this.value3;
   }

   public boolean isFlag() {
      return this.flag;
   }

   @Override
   public ScreenRectangle bounds() {
      return this.rect2;
   }

   public float getValue() {
      return this.value;
   }

   @Override
   public void buildVertices(VertexConsumer consumer) {
      if (this.flag) {
         this.drawGlyphs(consumer, this.value + this.value3, this.value2 + this.value4, this.count2);
      }

      this.drawGlyphs(consumer, this.value, this.value2, this.count);
   }

   public int getCount4() {
      return this.count4;
   }

   public int getCount2() {
      return this.count2;
   }

   public float getValue4() {
      return this.value4;
   }

   public int getCount() {
      return this.count;
   }

   @Override
   public TextureSetup textureSetup() {
      return this.textureSetup;
   }

   @Override
   public RenderPipeline pipeline() {
      return this.pipeline;
   }

   private void drawGlyphs(VertexConsumer consumer, float f, float f2, int n) {
      Iterator it = this.textLineRenderData.getList().iterator();

      while (it.hasNext()) {
         SizedGlyph sizedGlyph;
         GlyphRenderData glyphRenderData = (sizedGlyph = (SizedGlyph)it.next()).getGlyphRenderData();
         float f3 = (float)(f + sizedGlyph.getAmount() + glyphRenderData.getAmount());
         float f4 = (float)(f2 + glyphRenderData.getAmount2());
         float f5 = (float)(f3 + glyphRenderData.getAmount3());
         float f6 = (float)(f4 + glyphRenderData.getAmount4());
         float f7 = (glyphRenderData.getCount() + 0.5F) / this.count3;
         float f8 = (glyphRenderData.getCount2() + 0.5F) / this.count4;
         float f9 = (glyphRenderData.getCount() + glyphRenderData.getCount3() - 0.5F) / this.count3;
         float f10 = (glyphRenderData.getCount2() + glyphRenderData.getCount4() - 0.5F) / this.count4;
         consumer.addVertexWith2DPose(this.matrix3x2f, f3, f4).setUv(f7, f8).setColor(n);
         consumer.addVertexWith2DPose(this.matrix3x2f, f3, f6).setUv(f7, f10).setColor(n);
         consumer.addVertexWith2DPose(this.matrix3x2f, f5, f6).setUv(f9, f10).setColor(n);
         consumer.addVertexWith2DPose(this.matrix3x2f, f5, f4).setUv(f9, f8).setColor(n);
      }
   }
}
