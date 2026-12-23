package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.GuiBannerResultRenderer;
import net.minecraft.client.gui.render.pip.GuiBookModelRenderer;
import net.minecraft.client.gui.render.pip.GuiEntityRenderer;
import net.minecraft.client.gui.render.pip.GuiProfilerChartRenderer;
import net.minecraft.client.gui.render.pip.GuiSignRenderer;
import net.minecraft.client.gui.render.pip.GuiSkinRenderer;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.resources.model.AtlasManager;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.render.IMixinGuiGraphics;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.render.graphic.IGraphic;
import org.rusherhack.mixin.duck.ExtBufferBuilder;

public final class Renderer2DImpl implements IRenderer2D {
   private final FeatureRenderDispatcher featureRenderDispatcher;
   private IFontRenderer fontRenderer;
   private int scissorDepth;
   private final GuiRenderer guiRenderer;
   public static final Renderer2DImpl renderer2DImpl = new Renderer2DImpl();
   private boolean ownsFrame;
   private boolean building = false;
   private GuiGraphics guiGraphics = null;
   private final GuiRenderState guiRenderState;
   private final SubmitNodeStorage submitNodeStorage;

   @Override
   public void end() {
      if (!this.isBuilding()) {
         throw new IllegalStateException("Not building");
      }

      GuiGraphics graphics = this.guiGraphics;

      for (int i = 0; i < this.scissorDepth; ) {
         i++;
         graphics.disableScissor();
      }

      if (this.fontRenderer != null) {
         this.fontRenderer.end();
      }

      this.fontRenderer = null;
      boolean flag = this.ownsFrame;
      this.building = false;
      this.guiGraphics = null;
      this.ownsFrame = false;
      this.scissorDepth = 0;
      if (flag) {
         GpuBufferSlice gpuBufferSlice;
         if ((gpuBufferSlice = RenderSystem.getShaderFog()) == null) {
            throw new IllegalStateException("Shader fog buffer is not available");
         }

         this.guiRenderer.render(gpuBufferSlice);
         this.guiRenderer.incrementFrameNumber();
         this.submitNodeStorage.endFrame();
         this.featureRenderDispatcher.endFrame();
      }
   }

   @Override
   public void begin(GuiGraphics graphics) {
      this.begin(graphics, CustomFontRenderer.ALT);
   }

   @Override
   public void drawEllipse(double d, double d2, double d3, double d4, float f, int n, int n2) {
      Matrix3x2f matrix3x2f = new Matrix3x2f(this.guiGraphics.pose());
      float f2 = (float)(d - d3);
      float f3 = (float)(d2 - d4);
      float f4 = (float)d3 * 2.0F;
      float f5 = (float)d4 * 2.0F;
      RectRenderState rectRenderState = new RectRenderState(PipelineManager.ELLIPSE, TextureSetup.noTexture(), this.guiGraphics, this.computeBounds(f2, f3, f4, f5), a -> {
         VertexConsumer consumer = a;
         ExtBufferBuilder extBufferBuilder;
         (extBufferBuilder = (ExtBufferBuilder)consumer).addVertexWith2DPose(matrix3x2f, f2, f3 + f5);
         extBufferBuilder.setUv(0.0F, 0.0F);
         extBufferBuilder.rusherhack$setDimensions(f4, f5);
         extBufferBuilder.setLineWidth(f);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, f2 + f4, f3 + f5);
         extBufferBuilder.setUv(f4, 0.0F);
         extBufferBuilder.rusherhack$setDimensions(f4, f5);
         extBufferBuilder.setLineWidth(f);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, f2 + f4, f3);
         extBufferBuilder.setUv(f4, f5);
         extBufferBuilder.rusherhack$setDimensions(f4, f5);
         extBufferBuilder.setLineWidth(f);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, f2, f3);
         extBufferBuilder.setUv(0.0F, f5);
         extBufferBuilder.rusherhack$setDimensions(f4, f5);
         extBufferBuilder.setLineWidth(f);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
      });
      ((IMixinGuiGraphics)this.guiGraphics).getGuiRenderState().submitGuiElement(rectRenderState);
   }

   @Override
   public void drawGradientRectangle(double d, double d2, double d3, double d4, double d5, double d6, int n, int n2) {
      Matrix3x2f matrix3x2f = new Matrix3x2f(this.guiGraphics.pose());
      float f = (float)(d3 - d);
      float f2 = (float)(d4 - d2);
      RectRenderState rectRenderState = new RectRenderState(PipelineManager.renderPipeline, TextureSetup.noTexture(), this.guiGraphics, this.computeBounds(d, d2, d5, d6), a -> {
         VertexConsumer consumer = a;
         ExtBufferBuilder extBufferBuilder;
         (extBufferBuilder = (ExtBufferBuilder)consumer).addVertexWith2DPose(matrix3x2f, (float)d, (float)d2);
         extBufferBuilder.rusherhack$setLocalCoord(0.0F, 0.0F);
         extBufferBuilder.rusherhack$setDimensions(f, f2);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, (float)d, (float)(d2 + d6));
         extBufferBuilder.rusherhack$setLocalCoord(0.0F, (float)d6);
         extBufferBuilder.rusherhack$setDimensions(f, f2);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, (float)(d + d5), (float)(d2 + d6));
         extBufferBuilder.rusherhack$setLocalCoord((float)d5, (float)d6);
         extBufferBuilder.rusherhack$setDimensions(f, f2);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, (float)(d + d5), (float)d2);
         extBufferBuilder.rusherhack$setLocalCoord((float)d5, 0.0F);
         extBufferBuilder.rusherhack$setDimensions(f, f2);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
      });
      ((IMixinGuiGraphics)this.guiGraphics).getGuiRenderState().submitGuiElement(rectRenderState);
   }

   @Override
   public void drawLine(double d, double d2, double d3, double d4, float f, int n) {
      Matrix3x2f matrix3x2f = new Matrix3x2f(this.guiGraphics.pose());
      float f2 = (float)d;
      float f3 = (float)d2;
      float f4 = (float)d3;
      float f5 = (float)d4;
      float f6 = f4 - f2;
      float f7 = f5 - f3;
      float f8;
      if (!((f8 = (float)Math.sqrt(f6 * f6 + f7 * f7)) < 1.0E-5F)) {
         float f9 = f * 0.5F;
         float f10 = -f7 / f8 * f9;
         float f11 = f6 / f8 * f9;
         float f12 = f2 + f10;
         float f13 = f3 + f11;
         float f14 = f2 - f10;
         float f15 = f3 - f11;
         float f16 = f4 + f10;
         float f17 = f5 + f11;
         float f18 = f4 - f10;
         float f19 = f5 - f11;
         double d5 = Math.ceil(f) + 2.0;
         double d6 = Math.min(d, d3) - d5;
         double d7 = Math.min(d2, d4) - d5;
         double d8 = Math.abs(d3 - d) + d5 * 2.0;
         double d9 = Math.abs(d4 - d2) + d5 * 2.0;
         RectRenderState rectRenderState = new RectRenderState(PipelineManager.TRIANGLES, TextureSetup.noTexture(), this.guiGraphics, this.computeBounds(d6, d7, d8, d9), a -> {
            VertexConsumer consumer = a;
            consumer.addVertexWith2DPose(matrix3x2f, f12, f13).setColor(n);
            consumer.addVertexWith2DPose(matrix3x2f, f16, f17).setColor(n);
            consumer.addVertexWith2DPose(matrix3x2f, f18, f19).setColor(n);
            consumer.addVertexWith2DPose(matrix3x2f, f14, f15).setColor(n);
            consumer.addVertexWith2DPose(matrix3x2f, f18, f19).setColor(n);
            consumer.addVertexWith2DPose(matrix3x2f, f12, f13).setColor(n);
         });
         ((IMixinGuiGraphics)this.guiGraphics).getGuiRenderState().submitGuiElement(rectRenderState);
      }
   }

   private void renderPart(GuiGraphics graphics, Matrix3x2fStack pose, IFontRenderer font, boolean flag) {
      if (this.isBuilding()) {
         throw new IllegalStateException("Already building");
      }

      this.guiGraphics = graphics;
      ((IMixinGuiGraphics)this.guiGraphics).setPose(pose);
      this.building = true;
      this.ownsFrame = flag;
      this.scissorDepth = 0;
      this.fontRenderer = font;
      if (this.fontRenderer != null) {
         this.fontRenderer.begin(graphics);
      }
   }

   public Renderer2DImpl() {
      this.ownsFrame = false;
      this.fontRenderer = null;
      this.guiRenderState = new GuiRenderState();
      this.submitNodeStorage = new SubmitNodeStorage();
      this.scissorDepth = 0;
      BufferSource bufferSource = Globals.mc.renderBuffers().bufferSource();
      AtlasManager atlasManager = Globals.mc.getAtlasManager();
      this.featureRenderDispatcher = new FeatureRenderDispatcher(
         this.submitNodeStorage,
         Globals.mc.getBlockRenderer(),
         bufferSource,
         atlasManager,
         Globals.mc.renderBuffers().outlineBufferSource(),
         Globals.mc.renderBuffers().crumblingBufferSource(),
         Globals.mc.font
      );
      this.guiRenderer = new GuiRenderer(
         this.guiRenderState,
         bufferSource,
         this.submitNodeStorage,
         this.featureRenderDispatcher,
         List.of(
            new GuiEntityRenderer(bufferSource, Globals.mc.getEntityRenderDispatcher()),
            new GuiSkinRenderer(bufferSource),
            new GuiBookModelRenderer(bufferSource),
            new GuiBannerResultRenderer(bufferSource, atlasManager),
            new GuiSignRenderer(bufferSource, atlasManager),
            new GuiProfilerChartRenderer(bufferSource)
         )
      );
   }

   @Override
   public void drawRectangle(double d, double d2, double d3, double d4, float f, int n, int n2) {
      Matrix3x2f matrix3x2f = new Matrix3x2f(this.guiGraphics.pose());
      RectRenderState rectRenderState = new RectRenderState(PipelineManager.RECT, TextureSetup.noTexture(), this.guiGraphics, this.computeBounds(d, d2, d3, d4), a -> {
         VertexConsumer consumer = a;
         ExtBufferBuilder extBufferBuilder;
         (extBufferBuilder = (ExtBufferBuilder)consumer).addVertexWith2DPose(matrix3x2f, (float)d, (float)(d2 + d4));
         extBufferBuilder.setUv(0.0F, 0.0F);
         extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d4);
         extBufferBuilder.setLineWidth(f);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, (float)(d + d3), (float)(d2 + d4));
         extBufferBuilder.setUv((float)d3, 0.0F);
         extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d4);
         extBufferBuilder.setLineWidth(f);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, (float)(d + d3), (float)d2);
         extBufferBuilder.setUv((float)d3, (float)d4);
         extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d4);
         extBufferBuilder.setLineWidth(f);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, (float)d, (float)d2);
         extBufferBuilder.setUv(0.0F, (float)d4);
         extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d4);
         extBufferBuilder.setLineWidth(f);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
      });
      ((IMixinGuiGraphics)this.guiGraphics).getGuiRenderState().submitGuiElement(rectRenderState);
   }

   @Override
   public boolean isBuilding() {
      return this.building;
   }

   @Override
   public void popScissorBox() {
      this.guiGraphics.disableScissor();
      this.scissorDepth--;
      if (this.scissorDepth < 0) {
         throw new IllegalStateException("No scissorbox to pop");
      }
   }

   @Override
   public void drawGraphicRectangle(IGraphic graphic, double d, double d2, double d3, double d4, float f, double d5) {
      if (graphic != null && d3 != 0.0 && d4 != 0.0 && !(f <= 0.0F)) {
         CachedFontTexture cachedFontTexture;
         if ((cachedFontTexture = GuiTextureAtlas.getOrCreateTexture(graphic)) != null && cachedFontTexture.getIdentifier() != null) {
            AbstractTexture abstractTexture = Globals.mc.getTextureManager().getTexture(cachedFontTexture.getIdentifier());
            Matrix3x2f matrix3x2f = new Matrix3x2f(this.guiGraphics.pose());
            float f2 = (float)graphic.getXOffset() / cachedFontTexture.getWidth();
            float f3 = (float)graphic.getYOffset() / cachedFontTexture.getHeight();
            float f4 = (float)(graphic.getXOffset() + graphic.getWidth()) / cachedFontTexture.getWidth();
            float f5 = (float)(graphic.getYOffset() + graphic.getHeight()) / cachedFontTexture.getHeight();
            int n = ARGB.white(f);
            if (d5 <= 0.0) {
               RectRenderState rectRenderState = new RectRenderState(
                  RenderPipelines.GUI_TEXTURED,
                  TextureSetup.singleTexture(abstractTexture.getTextureView(), abstractTexture.getSampler()),
                  this.guiGraphics,
                  this.computeBounds(d, d2, d3, d4),
                  a -> {
                     VertexConsumer consumer = a;
                     Matrix3x2f matrix3x2f2 = matrix3x2f;
                     consumer.addVertexWith2DPose(matrix3x2f2, (float)d, (float)d2).setUv(f2, f3).setColor(n);
                     consumer.addVertexWith2DPose(matrix3x2f2, (float)d, (float)(d2 + d4)).setUv(f2, f5).setColor(n);
                     consumer.addVertexWith2DPose(matrix3x2f2, (float)(d + d3), (float)(d2 + d4)).setUv(f4, f5).setColor(n);
                     consumer.addVertexWith2DPose(matrix3x2f2, (float)(d + d3), (float)d2).setUv(f4, f3).setColor(n);
                  }
               );
               ((IMixinGuiGraphics)this.guiGraphics).getGuiRenderState().submitGuiElement(rectRenderState);
            } else {
               RectRenderState rectRenderState2 = new RectRenderState(
                  PipelineManager.renderPipeline2,
                  TextureSetup.singleTexture(abstractTexture.getTextureView(), abstractTexture.getSampler()),
                  this.guiGraphics,
                  this.computeBounds(d, d2, d3, d4),
                  a2 -> {
                     VertexConsumer consumer2 = a2;
                     ExtBufferBuilder extBufferBuilder;
                     (extBufferBuilder = (ExtBufferBuilder)consumer2).addVertexWith2DPose(matrix3x2f, (float)d, (float)d2);
                     extBufferBuilder.setUv(f2, f3);
                     extBufferBuilder.rusherhack$setLocalCoord(0.0F, 0.0F);
                     extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d4);
                     extBufferBuilder.rusherhack$setRadius((float)d5);
                     extBufferBuilder.setColor(n);
                     extBufferBuilder.addVertexWith2DPose(matrix3x2f, (float)d, (float)(d2 + d4));
                     extBufferBuilder.setUv(f2, f5);
                     extBufferBuilder.rusherhack$setLocalCoord(0.0F, (float)d4);
                     extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d4);
                     extBufferBuilder.rusherhack$setRadius((float)d5);
                     extBufferBuilder.setColor(n);
                     extBufferBuilder.addVertexWith2DPose(matrix3x2f, (float)(d + d3), (float)(d2 + d4));
                     extBufferBuilder.setUv(f4, f5);
                     extBufferBuilder.rusherhack$setLocalCoord((float)d3, (float)d4);
                     extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d4);
                     extBufferBuilder.rusherhack$setRadius((float)d5);
                     extBufferBuilder.setColor(n);
                     extBufferBuilder.addVertexWith2DPose(matrix3x2f, (float)(d + d3), (float)d2);
                     extBufferBuilder.setUv(f4, f3);
                     extBufferBuilder.rusherhack$setLocalCoord((float)d3, 0.0F);
                     extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d4);
                     extBufferBuilder.rusherhack$setRadius((float)d5);
                     extBufferBuilder.setColor(n);
                  }
               );
               ((IMixinGuiGraphics)this.guiGraphics).getGuiRenderState().submitGuiElement(rectRenderState2);
            }
         }
      }
   }

   private ScreenRectangle computeBounds(double d, double d2, double d3, double d4) {
      ScreenRectangle screenRectangle = ((IMixinGuiGraphics)this.guiGraphics).getScissorStack().peek();
      int n = Mth.floor(d);
      int n2 = Mth.floor(d2);
      int n3 = Mth.ceil(d + d3);
      int n4 = Mth.ceil(d2 + d4);
      ScreenRectangle screenRectangle2 = new ScreenRectangle(n, n2, n3 - n, n4 - n2).transformMaxBounds(this.guiGraphics.pose());
      return screenRectangle != null ? screenRectangle.intersection(screenRectangle2) : screenRectangle2;
   }

   @Override
   public void begin(GuiGraphics graphics, IFontRenderer font) {
      this.renderPart(graphics, graphics.pose(), font, false);
   }

   @Override
   public void scissorBox(double d, double d2, double d3, double d4) {
      this.guiGraphics.enableScissor(Mth.floor(d), Mth.floor(d2), Mth.ceil(d + d3), Mth.ceil(d2 + d4));
      this.scissorDepth++;
   }

   @Override
   public void queue(Runnable task) {
   }

   @Override
   public void drawTriangle(double d, double d2, double d3, double d4, float f, int n, int n2) {
      Matrix3x2f matrix3x2f = new Matrix3x2f(this.guiGraphics.pose());
      double d5 = Math.toRadians(d4);
      double d6 = d3 / 2.0 * Math.sqrt(3.0) * 2.0 / 3.0;
      float f2 = (float)(d + d6 * Math.cos(d5 + (Math.PI / 2)));
      float f3 = (float)(d2 - d6 * Math.sin(d5 + (Math.PI / 2)));
      float f4 = (float)(d + d6 * Math.cos(d5 + (Math.PI / 2) + (Math.PI * 2.0 / 3.0)));
      float f5 = (float)(d2 - d6 * Math.sin(d5 + (Math.PI / 2) + (Math.PI * 2.0 / 3.0)));
      float f6 = (float)(d + d6 * Math.cos(d5 + (Math.PI / 2) + (Math.PI * 4.0 / 3.0)));
      float f7 = (float)(d2 - d6 * Math.sin(d5 + (Math.PI / 2) + (Math.PI * 4.0 / 3.0)));
      double d7 = Math.min(f2, Math.min(f4, f6));
      double d8 = Math.min(f3, Math.min(f5, f7));
      double d9 = Math.max(f2, Math.max(f4, f6));
      double d10 = Math.max(f3, Math.max(f5, f7));
      double d11 = d9 - d7;
      double d12 = d10 - d8;
      RectRenderState rectRenderState = new RectRenderState(PipelineManager.TRIANGLE, TextureSetup.noTexture(), this.guiGraphics, this.computeBounds(d7, d8, d11, d12), a -> {
         VertexConsumer consumer = a;
         ExtBufferBuilder extBufferBuilder;
         (extBufferBuilder = (ExtBufferBuilder)consumer).addVertexWith2DPose(matrix3x2f, f2, f3);
         extBufferBuilder.setUv(1.0F, 0.0F);
         extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d3);
         extBufferBuilder.setLineWidth(f * Globals.mc.getWindow().getGuiScale());
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, f4, f5);
         extBufferBuilder.setUv(0.0F, 1.0F);
         extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d3);
         extBufferBuilder.setLineWidth(f * Globals.mc.getWindow().getGuiScale());
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, f6, f7);
         extBufferBuilder.setUv(0.0F, 0.0F);
         extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d3);
         extBufferBuilder.setLineWidth(f * Globals.mc.getWindow().getGuiScale());
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
      });
      ((IMixinGuiGraphics)this.guiGraphics).getGuiRenderState().submitGuiElement(rectRenderState);
   }

   @Override
   public void begin(Matrix3x2fStack pose, IFontRenderer font) {
      int n = (int)Globals.mc.mouseHandler.getScaledXPos(Globals.mc.getWindow());
      int n2 = (int)Globals.mc.mouseHandler.getScaledYPos(Globals.mc.getWindow());
      GuiGraphics graphics = new GuiGraphics(Globals.mc, this.guiRenderState, n, n2);
      this.renderPart(graphics, pose, font, true);
   }

   @Override
   public void flushQueue() {
   }

   @Override
   public void drawRoundedRectangle(double d, double d2, double d3, double d4, double d5, float f, int n, int n2) {
      Matrix3x2f matrix3x2f = new Matrix3x2f(this.guiGraphics.pose());
      RectRenderState rectRenderState = new RectRenderState(PipelineManager.renderPipeline3, TextureSetup.noTexture(), this.guiGraphics, this.computeBounds(d, d2, d3, d4), a -> {
         VertexConsumer consumer = a;
         ExtBufferBuilder extBufferBuilder;
         (extBufferBuilder = (ExtBufferBuilder)consumer).addVertexWith2DPose(matrix3x2f, (float)d, (float)(d2 + d4));
         extBufferBuilder.setUv(0.0F, 0.0F);
         extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d4);
         extBufferBuilder.rusherhack$setRadius((float)d5);
         extBufferBuilder.setLineWidth(f);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, (float)(d + d3), (float)(d2 + d4));
         extBufferBuilder.setUv((float)d3, 0.0F);
         extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d4);
         extBufferBuilder.rusherhack$setRadius((float)d5);
         extBufferBuilder.setLineWidth(f);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, (float)(d + d3), (float)d2);
         extBufferBuilder.setUv((float)d3, (float)d4);
         extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d4);
         extBufferBuilder.rusherhack$setRadius((float)d5);
         extBufferBuilder.setLineWidth(f);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
         extBufferBuilder.addVertexWith2DPose(matrix3x2f, (float)d, (float)d2);
         extBufferBuilder.setUv(0.0F, (float)d4);
         extBufferBuilder.rusherhack$setDimensions((float)d3, (float)d4);
         extBufferBuilder.rusherhack$setRadius((float)d5);
         extBufferBuilder.setLineWidth(f);
         extBufferBuilder.setColor(n);
         extBufferBuilder.rusherhack$setOutlineColor(n2);
      });
      ((IMixinGuiGraphics)this.guiGraphics).getGuiRenderState().submitGuiElement(rectRenderState);
   }

   @Override
   public IFontRenderer getFontRenderer() {
      return this.fontRenderer;
   }

   @Override
   public void begin(Matrix3x2fStack pose) {
      this.begin(pose, CustomFontRenderer.ALT);
   }
}
