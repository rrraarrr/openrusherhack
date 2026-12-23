package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import org.rusherhack.client.impl.module.client.DebugModule;
import org.rusherhack.mixin.MixinHelper;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.IndexType;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.function.BiFunction;
import net.minecraft.client.renderer.CachedOrthoProjectionMatrixBuffer;
import net.minecraft.client.renderer.DynamicUniformStorage;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.BlockFeatureRenderer;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelPartFeatureRenderer;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup.OutlineProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.screen.EventResizeDisplay;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class ChamsShaderManager implements Globals {
   private GpuBuffer gpuBuffer;
   private final TextFeatureRenderer textFeatureRenderer;
   public static final RenderPipeline OUTLINE_VERTICAL = RenderPipeline.builder(new Snippet[]{RenderPipelines.MATRICES_PROJECTION_SNIPPET})
      .withVertexShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/passthrough"))
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
      .withFragmentShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/outline"))
      .withSampler("image")
      .withUniform("OutlineUniforms", UniformType.UNIFORM_BUFFER)
      .withCull(false)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withShaderDefine("OUTLINE_VERTICAL")
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/outline_vertical"))
      .build();
   private CustomSubmitNodeStorage customSubmitNodeStorage;
   private static TextureTarget visibleTarget;
   public static RenderPipeline OUTLINE_VISIBLE_PIPELINE;
   private final ModelFeatureRenderer modelFeatureRenderer = new ModelFeatureRenderer();
   private final CachedOrthoProjectionMatrixBuffer cachedOrthoProjectionMatrixBuffer;
   private final CustomOutlineBufferSource outlineBufferSource;
   private static final BiFunction<Identifier, Boolean, RenderType> OUTLINE_VISIBLE_RENDER_TYPE = Util.memoize((a, b) -> {
      Boolean flag = b;
      Identifier id = a;
      return createOutlineRenderType("rusherhack_outline_visible", id, flag, ChamsShaderManager.OUTLINE_VISIBLE_OUTPUT_TARGET, ChamsShaderManager.renderPipeline, OUTLINE_VISIBLE_PIPELINE);
   });
   private final ModelPartFeatureRenderer modelPartFeatureRenderer = new ModelPartFeatureRenderer();
   private final CustomFeatureRenderer customFeatureRenderer;
   public static final RenderPipeline renderPipeline;
   private static TextureTarget outlineTarget;
   private static final OutputTarget OUTLINE_VISIBLE_OUTPUT_TARGET = new OutputTarget("rusherhack_outline_visible_target", () -> visibleTarget);
   private final BlockFeatureRenderer blockFeatureRenderer;
   private boolean initialized;
   static final BiFunction<Identifier, Boolean, RenderType> OUTLINE_RENDER_TYPE = Util.memoize((a2, b2) -> {
      Boolean flag2 = b2;
      Identifier id2 = a2;
      return createOutlineRenderType("rusherhack_outline", id2, flag2, ChamsShaderManager.OUTLINE_OUTPUT_TARGET, RenderPipelines.OUTLINE_CULL, RenderPipelines.OUTLINE_NO_CULL);
   });
   private IndexType indexType;
   private final CustomOutlineBufferSource visibleOutlineBufferSource;
   private boolean delegateToGameRenderer;
   private GpuBuffer gpuBuffer2;
   private static final OutputTarget OUTLINE_OUTPUT_TARGET = new OutputTarget("rusherhack_outline_target", () -> outlineTarget);
   private final ItemFeatureRenderer itemFeatureRenderer;
   private static final TextureTarget tempTarget;
   public static final RenderPipeline OUTLINE = RenderPipeline.builder(new Snippet[]{RenderPipelines.MATRICES_PROJECTION_SNIPPET})
      .withVertexShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/passthrough"))
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
      .withFragmentShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/outline"))
      .withSampler("image")
      .withSampler("fillImage")
      .withUniform("OutlineUniforms", UniformType.UNIFORM_BUFFER)
      .withCull(false)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/outline"))
      .build();
   private GpuBufferSlice gpuBufferSlice;
   private final DynamicUniformStorage<ChamsUniformData> dynamicUniformStorage;
   private boolean drawFill;

   public CustomSubmitNodeStorage getSubmitNodeStorage() {
      if (this.customSubmitNodeStorage == null) {
         this.customSubmitNodeStorage = new CustomSubmitNodeStorage(this.delegateToGameRenderer ? Globals.mc.gameRenderer.getSubmitNodeStorage() : null);
      }

      return this.customSubmitNodeStorage;
   }

   public GpuBufferSlice updateUniforms(boolean flag, float f, int n, boolean flag2, int n2, boolean flag3, boolean flag4, float f2, float f3) {
      this.drawFill = flag;
      return this.gpuBufferSlice = this.dynamicUniformStorage
         .writeUniform(new ChamsUniformData(Globals.mc.getWindow().getWidth(), Globals.mc.getWindow().getHeight(), flag, f, n, flag2, n2, flag3, flag4, f2, f3));
   }

   public void setColor(int n) {
      this.getSubmitNodeStorage().setOutlineColor(n);
      this.getOutlineBufferSource().setColor(n);
   }

   public void renderOutline() {
RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(outlineTarget.getColorTexture(), 0, outlineTarget.getDepthTexture(), 1.0);
RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(tempTarget.getColorTexture(), 0, tempTarget.getDepthTexture(), 1.0);
RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(visibleTarget.getColorTexture(), 0, visibleTarget.getDepthTexture(), 1.0);
MixinHelper.cancelBaseFeatureRendering = true;
for (SubmitNodeCollection col : this.getSubmitNodeStorage().getSubmitsPerOrder().values()) {
   this.renderFeatures(col, this.outlineBufferSource);
   if (this.drawFill) {
      this.renderFeatures(col, this.visibleOutlineBufferSource);
   }
}
MixinHelper.cancelBaseFeatureRendering = false;
this.getSubmitNodeStorage().endFrame();
this.getSubmitNodeStorage().clear();
Globals.mc.renderBuffers().bufferSource().endBatch();
this.outlineBufferSource.endOutlineBatch();
if (this.drawFill) {
   this.visibleOutlineBufferSource.endOutlineBatch();
}
this.initialized = false;
com.mojang.blaze3d.vertex.VertexFormat fmt = OUTLINE.getVertexFormat();
try (com.mojang.blaze3d.vertex.ByteBufferBuilder bbb = com.mojang.blaze3d.vertex.ByteBufferBuilder.exactlySized(4 * fmt.getVertexSize())) {
   com.mojang.blaze3d.vertex.BufferBuilder bb = new com.mojang.blaze3d.vertex.BufferBuilder(bbb, Mode.QUADS, fmt);
   int w = Globals.mc.getWindow().getWidth();
   int h = Globals.mc.getWindow().getHeight();
   bb.addVertex(0.0F, 0.0F, 0.0F);
   bb.addVertex(w, 0.0F, 0.0F);
   bb.addVertex(w, h, 0.0F);
   bb.addVertex(0.0F, h, 0.0F);
   try (com.mojang.blaze3d.vertex.MeshData md = bb.buildOrThrow()) {
      this.gpuBuffer = fmt.uploadImmediateVertexBuffer(md.vertexBuffer());
      if (md.indexBuffer() == null) {
         RenderSystem.AutoStorageIndexBuffer ib = RenderSystem.getSequentialBuffer(md.drawState().mode());
         this.gpuBuffer2 = ib.getBuffer(md.drawState().indexCount());
         this.indexType = ib.type();
      } else {
         this.gpuBuffer2 = fmt.uploadImmediateIndexBuffer(md.indexBuffer());
         this.indexType = md.drawState().indexType();
      }
   }
}
com.mojang.blaze3d.buffers.GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
   new org.joml.Matrix4f().setTranslation(0.0F, 0.0F, -11000.0F),
   new org.joml.Vector4f(1.0F, 1.0F, 1.0F, 1.0F),
   new org.joml.Vector3f(),
   new org.joml.Matrix4f()
);
RenderSystem.backupProjectionMatrix();
RenderSystem.setProjectionMatrix(this.cachedOrthoProjectionMatrixBuffer.getBuffer(Globals.mc.getWindow().getWidth(), Globals.mc.getWindow().getHeight()), com.mojang.blaze3d.ProjectionType.ORTHOGRAPHIC);
try (com.mojang.blaze3d.systems.RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
      () -> "RusherHack Outline Shader Pass 1", tempTarget.getColorTextureView(), java.util.OptionalInt.empty(), tempTarget.getDepthTextureView(), java.util.OptionalDouble.empty())) {
   pass.setPipeline(OUTLINE_VERTICAL);
   RenderSystem.bindDefaultUniforms(pass);
   pass.setUniform("DynamicTransforms", transforms);
   pass.setUniform("OutlineUniforms", this.gpuBufferSlice);
   pass.bindTexture("image", outlineTarget.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(com.mojang.blaze3d.textures.FilterMode.NEAREST));
   pass.setVertexBuffer(0, this.gpuBuffer);
   pass.setIndexBuffer(this.gpuBuffer2, this.indexType);
   pass.drawIndexed(0, 0, 6, 1);
}
try (com.mojang.blaze3d.systems.RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
      () -> "RusherHack Outline Shader Pass 2", outlineTarget.getColorTextureView(), java.util.OptionalInt.empty(), outlineTarget.getDepthTextureView(), java.util.OptionalDouble.empty())) {
   pass.setPipeline(OUTLINE);
   RenderSystem.bindDefaultUniforms(pass);
   pass.setUniform("DynamicTransforms", transforms);
   pass.setUniform("OutlineUniforms", this.gpuBufferSlice);
   pass.bindTexture("image", tempTarget.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(com.mojang.blaze3d.textures.FilterMode.NEAREST));
   pass.bindTexture("fillImage", visibleTarget.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(com.mojang.blaze3d.textures.FilterMode.NEAREST));
   pass.setVertexBuffer(0, this.gpuBuffer);
   pass.setIndexBuffer(this.gpuBuffer2, this.indexType);
   pass.drawIndexed(0, 0, 6, 1);
}
outlineTarget.blitAndBlendToTexture(Globals.mc.getMainRenderTarget().getColorTextureView());
RenderSystem.restoreProjectionMatrix();
this.dynamicUniformStorage.endFrame();
DebugModule ss = RusherHackClient.rusherHackClient.getModuleManager().getModule(DebugModule.class);
if (ss != null && ss.isToggled()) {
   net.minecraft.client.Screenshot.takeScreenshot(outlineTarget, img -> {
      try {
         img.writeToFile(new java.io.File("outline-screenshot.png"));
      } catch (java.io.IOException e) {
         RusherHackClient.logger.error("Failed to save screenshot!", e);
      }
   });
   ss.setToggled(false);
}
   }

   static {
      Builder builder = RenderPipeline.builder(new Snippet[]{RenderPipelines.MATRICES_PROJECTION_SNIPPET})
         .withVertexShader("core/rendertype_outline")
         .withFragmentShader("core/rendertype_outline")
         .withSampler("Sampler0");
      int n = 1;
      renderPipeline = builder.withDepthWrite(true)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, Mode.QUADS)
         .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/outline_depth_cull"))
         .build();
      builder = RenderPipeline.builder(new Snippet[]{RenderPipelines.MATRICES_PROJECTION_SNIPPET})
         .withVertexShader("core/rendertype_outline")
         .withFragmentShader("core/rendertype_outline")
         .withSampler("Sampler0");
      OUTLINE_VISIBLE_PIPELINE = builder.withDepthWrite(true)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, Mode.QUADS)
         .withCull(false)
         .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/outline_depth_no_cull"))
         .build();
      n = Globals.mc.getWindow().getWidth();
      int height = Globals.mc.getWindow().getHeight();
      outlineTarget = new TextureTarget("rusherhack_outline_target", n, height, true);
      n = Globals.mc.getWindow().getWidth();
      height = Globals.mc.getWindow().getHeight();
      tempTarget = new TextureTarget("rusherhack_outline_target2", n, height, true);
      n = Globals.mc.getWindow().getWidth();
      height = Globals.mc.getWindow().getHeight();
      visibleTarget = new TextureTarget("rusherhack_outline_visible_target", n, height, true);
      PipelineManager.renderPipelineList.add(OUTLINE_VERTICAL);
      PipelineManager.renderPipelineList.add(OUTLINE);
      PipelineManager.renderPipelineList.add(renderPipeline);
      PipelineManager.renderPipelineList.add(OUTLINE_VISIBLE_PIPELINE);
   }

   private void renderFeatures(SubmitNodeCollection submitNodeCollection, CustomOutlineBufferSource customOutlineBufferSource) {
      this.modelFeatureRenderer.render(submitNodeCollection, Globals.mc.renderBuffers().bufferSource(), customOutlineBufferSource, Globals.mc.renderBuffers().crumblingBufferSource());
      this.modelPartFeatureRenderer.render(submitNodeCollection, Globals.mc.renderBuffers().bufferSource(), customOutlineBufferSource, Globals.mc.renderBuffers().crumblingBufferSource());
      this.itemFeatureRenderer.render(submitNodeCollection, Globals.mc.renderBuffers().bufferSource(), customOutlineBufferSource);
   }

   public OutlineBufferSource getOutlineBufferSource() {
      return this.outlineBufferSource;
   }

   @Subscribe
   private static void handleResizeDisplay(EventResizeDisplay event) {
      Window window = Globals.mc.getWindow();
      outlineTarget.resize(window.getWidth(), window.getHeight());
      tempTarget.resize(window.getWidth(), window.getHeight());
      visibleTarget.resize(window.getWidth(), window.getHeight());
   }

   @Subscribe
   private void onResizeDisplay(EventResizeDisplay event) {
      this.initialized = true;
   }

   public ChamsShaderManager(boolean flag) {
      this.textFeatureRenderer = new TextFeatureRenderer();
      this.itemFeatureRenderer = new ItemFeatureRenderer();
      this.customFeatureRenderer = new CustomFeatureRenderer();
      this.blockFeatureRenderer = new BlockFeatureRenderer();
      this.outlineBufferSource = new CustomOutlineBufferSource();
      this.visibleOutlineBufferSource = new CustomOutlineBufferSource(OUTLINE_VISIBLE_RENDER_TYPE);
      int n = new Std140SizeCalculator().putVec2().putInt().putFloat().putInt().putInt().putInt().putInt().putInt().putFloat().putFloat().get();
      this.dynamicUniformStorage = new DynamicUniformStorage<>("RusherHack Outline UBO", n, 1);
      this.gpuBufferSlice = this.dynamicUniformStorage.writeUniform(new ChamsUniformData(0.0F, 0.0F, false, 0.0F, 0, false, 0, false, false, 0.0F, 0.0F));
      this.gpuBuffer = null;
      this.gpuBuffer2 = null;
      this.indexType = null;
      this.initialized = true;
      this.delegateToGameRenderer = false;
      this.drawFill = false;
      this.cachedOrthoProjectionMatrixBuffer = new CachedOrthoProjectionMatrixBuffer("gui", 1000.0F, 11000.0F, true);
      RusherHackClient.eventBus.subscribe(this);
      this.delegateToGameRenderer = flag;
   }

   private static RenderType createOutlineRenderType(String str, Identifier id, boolean flag, OutputTarget outputTarget, RenderPipeline renderPipeline2, RenderPipeline renderPipeline3) {
      return RenderType.create(
         str,
         RenderSetup.builder(flag ? renderPipeline2 : renderPipeline3).withTexture("Sampler0", id).setOutputTarget(outputTarget).setOutline(OutlineProperty.IS_OUTLINE).createRenderSetup()
      );
   }
}
