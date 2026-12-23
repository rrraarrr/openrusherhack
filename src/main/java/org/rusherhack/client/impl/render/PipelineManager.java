package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import com.mojang.blaze3d.shaders.ShaderSource;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormat.Builder;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.apache.commons.io.IOUtils;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.core.logging.Logger;
import org.rusherhack.mixin.duck.ExtBufferBuilder;
import org.rusherhack.mixin.duck.ExtRenderPipeline;

public final class PipelineManager implements ShaderSource, Globals {
   private final HashMap<ShaderResource, String> shaderResourceMap = new HashMap<>();
   public static final List<RenderPipeline> renderPipelineList = new ArrayList<>();
   public static final VertexFormat vertexFormat = VertexFormat.builder().add("Position", VertexFormatElement.POSITION).add("UV0", VertexFormatElement.UV0).build();
   private static final Builder builder = VertexFormat.builder()
      .add("Position", VertexFormatElement.POSITION)
      .add("UV0", VertexFormatElement.UV0)
      .add("Dimensions", ExtBufferBuilder.DIMENSIONS_VERTEX_ATTRIBUTE_ELEMENT)
      .add("OutlineWidth", VertexFormatElement.LINE_WIDTH)
      .add("FillColor", VertexFormatElement.COLOR)
      .add("OutlineColor", ExtBufferBuilder.OUTLINE_COLOR_VERTEX_ATTRIBUTE_ELEMENT);
   private static final Snippet snippet = RenderPipeline.builder(new Snippet[]{RenderPipelines.MATRICES_PROJECTION_SNIPPET})
      .withBlend(BlendFunction.TRANSLUCENT)
      .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH, Mode.LINES)
      .withCull(false)
      .withFragmentShader("core/position_color")
      .withVertexShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/lines_3d"))
      .buildSnippet();
   private static final Snippet snippet2 = RenderPipeline.builder(new Snippet[]{RenderPipelines.MATRICES_PROJECTION_SNIPPET})
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withVertexShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/outlined_shape"))
      .buildSnippet();
   public static final RenderPipeline ELLIPSE = RenderPipeline.builder(new Snippet[]{PipelineManager.snippet2})
      .withVertexFormat(PipelineManager.builder.build(), Mode.QUADS)
      .withFragmentShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/ellipse"))
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/ellipse"))
      .build();
   public static final RenderPipeline BLUR_PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withCull(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withVertexFormat(PipelineManager.vertexFormat, Mode.TRIANGLES)
      .withVertexShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/blur"))
      .withFragmentShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/blur"))
      .withSampler("image")
      .withUniform("BlurUniforms", UniformType.UNIFORM_BUFFER)
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/blur"))
      .build();
   public static final RenderPipeline CHAMS_ENTITY_TRANSLUCENT_THROUGH_WALLS = RenderPipeline.builder(new Snippet[0])
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withUniform("Fog", UniformType.UNIFORM_BUFFER)
      .withUniform("Lighting", UniformType.UNIFORM_BUFFER)
      .withVertexShader("core/entity")
      .withFragmentShader("core/entity")
      .withSampler("Sampler0")
      .withSampler("Sampler1")
      .withSampler("Sampler2")
      .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, Mode.QUADS)
      .withShaderDefine("ALPHA_CUTOUT", 0.1F)
      .withShaderDefine("PER_FACE_LIGHTING")
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withDepthBias(-1.0F, -1000000.0F)
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/chams_entity_translucent_through_walls"))
      .build();
   public static final RenderPipeline LINES_3D = withLineSmooth(
      RenderPipeline.builder(new Snippet[]{PipelineManager.snippet})
         .withShaderDefine("REDUCED_LINE_WIDTH_SCALING")
         .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/lines_3d"))
         .build()
   );
   public static final RenderPipeline renderPipeline = RenderPipeline.builder(new Snippet[]{RenderPipelines.MATRICES_PROJECTION_SNIPPET})
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withVertexFormat(
         VertexFormat.builder()
            .add("Position", VertexFormatElement.POSITION)
            .add("LocalCoord", ExtBufferBuilder.LOCAL_COORD_VERTEX_ATTRIBUTE_ELEMENT)
            .add("GradientVector", ExtBufferBuilder.DIMENSIONS_VERTEX_ATTRIBUTE_ELEMENT)
            .add("StartColor", VertexFormatElement.COLOR)
            .add("EndColor", ExtBufferBuilder.OUTLINE_COLOR_VERTEX_ATTRIBUTE_ELEMENT)
            .build(),
         Mode.QUADS
      )
      .withVertexShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/gradient_rect"))
      .withFragmentShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/gradient_rect"))
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/gradient_rect"))
      .build();
   public static final RenderPipeline DEBUG_FILLED_BOX = RenderPipeline.builder(new Snippet[]{RenderPipelines.DEBUG_FILLED_SNIPPET})
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/debug_filled_box"))
      .build();
   public static final RenderPipeline TRIANGLES = RenderPipeline.builder(new Snippet[]{RenderPipelines.DEBUG_FILLED_SNIPPET})
      .withCull(false)
      .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, Mode.TRIANGLES)
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/triangles"))
      .build();
   public static final RenderPipeline DEBUG_FILLED_BOX_NO_DEPTH_TEST = RenderPipeline.builder(new Snippet[]{RenderPipelines.DEBUG_FILLED_SNIPPET})
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/debug_filled_box_no_depth_test"))
      .build();
   public static final RenderPipeline renderPipeline2 = RenderPipeline.builder(new Snippet[]{RenderPipelines.MATRICES_PROJECTION_SNIPPET})
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .withVertexFormat(
         VertexFormat.builder()
            .add("Position", VertexFormatElement.POSITION)
            .add("UV0", VertexFormatElement.UV0)
            .add("LocalCoord", ExtBufferBuilder.LOCAL_COORD_VERTEX_ATTRIBUTE_ELEMENT)
            .add("Dimensions", ExtBufferBuilder.DIMENSIONS_VERTEX_ATTRIBUTE_ELEMENT)
            .add("Radius", ExtBufferBuilder.RADIUS_VERTEX_ATTRIBUTE_ELEMENT)
            .add("Color", VertexFormatElement.COLOR)
            .build(),
         Mode.QUADS
      )
      .withVertexShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/graphic_rounded"))
      .withFragmentShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/graphic_rounded"))
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/graphic_rounded"))
      .build();
   public static final RenderPipeline CHAMS_ENTITY_GLINT_THROUGH_WALLS = RenderPipeline.builder(new Snippet[0])
      .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
      .withUniform("Projection", UniformType.UNIFORM_BUFFER)
      .withUniform("Fog", UniformType.UNIFORM_BUFFER)
      .withUniform("Globals", UniformType.UNIFORM_BUFFER)
      .withVertexShader("core/glint")
      .withFragmentShader("core/glint")
      .withSampler("Sampler0")
      .withVertexFormat(DefaultVertexFormat.POSITION_TEX, Mode.QUADS)
      .withDepthWrite(false)
      .withCull(false)
      .withDepthBias(-1.0F, -1000000.0F)
      .withBlend(BlendFunction.GLINT)
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/chams_entity_glint_through_walls"))
      .build();
   public static final RenderPipeline renderPipeline3 = RenderPipeline.builder(new Snippet[]{snippet2})
      .withVertexFormat(
         VertexFormat.builder()
            .add("Position", VertexFormatElement.POSITION)
            .add("UV0", VertexFormatElement.UV0)
            .add("Dimensions", ExtBufferBuilder.DIMENSIONS_VERTEX_ATTRIBUTE_ELEMENT)
            .add("Radius", ExtBufferBuilder.RADIUS_VERTEX_ATTRIBUTE_ELEMENT)
            .add("OutlineWidth", VertexFormatElement.LINE_WIDTH)
            .add("FillColor", VertexFormatElement.COLOR)
            .add("OutlineColor", ExtBufferBuilder.OUTLINE_COLOR_VERTEX_ATTRIBUTE_ELEMENT)
            .build(),
         Mode.QUADS
      )
      .withFragmentShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/rounded_rect"))
      .withVertexShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/rounded_rect"))
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/rounded_rect"))
      .build();
   public static final RenderPipeline renderPipeline4 = withLineSmooth(
      RenderPipeline.builder(new Snippet[]{snippet})
         .withShaderDefine("REDUCED_LINE_WIDTH_SCALING")
         .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/lines_3d"))
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .build()
   );
   public static final RenderPipeline RECT = RenderPipeline.builder(new Snippet[]{snippet2})
      .withVertexFormat(PipelineManager.builder.build(), Mode.QUADS)
      .withFragmentShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/rect"))
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/rect"))
      .build();
   public static final RenderPipeline TRIANGLE = RenderPipeline.builder(new Snippet[]{snippet2})
      .withVertexFormat(PipelineManager.builder.build(), Mode.TRIANGLES)
      .withVertexShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/triangle"))
      .withFragmentShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/triangle"))
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/triangle"))
      .build();
   public static final RenderPipeline DEBUG_QUADS = RenderPipeline.builder(new Snippet[]{RenderPipelines.DEBUG_FILLED_SNIPPET})
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/debug_quads"))
      .withCull(false)
      .build();
   public static final RenderPipeline DEBUG_QUADS_NO_DEPTH_TEST = RenderPipeline.builder(new Snippet[]{RenderPipelines.DEBUG_FILLED_SNIPPET})
      .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/debug_quads_no_depth_test"))
      .withCull(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .build();
   public static final PipelineManager INSTANCE = new PipelineManager();

   private static RenderPipeline withLineSmooth(RenderPipeline renderPipeline5) {
      ExtRenderPipeline extRenderPipeline = (ExtRenderPipeline)renderPipeline5;
      extRenderPipeline.rusherhack$setLineSmooth(true);
      return renderPipeline5;
   }

   private void loadBuiltinShaders() {
      this.loadShaderResource("rendertype/passthrough", ShaderType.VERTEX);
      this.loadShaderResource("rendertype/outlined_shape", ShaderType.VERTEX);
      this.loadShaderResource("rendertype/lines_3d", ShaderType.VERTEX);
      this.loadShaderResource("rendertype/ellipse", ShaderType.FRAGMENT);
      this.loadShaderResource("rendertype/rect", ShaderType.FRAGMENT);
      this.loadShaderResource("rendertype/gradient_rect", ShaderType.FRAGMENT);
      this.loadShaderResource("rendertype/gradient_rect", ShaderType.VERTEX);
      this.loadShaderResource("rendertype/triangle", ShaderType.FRAGMENT);
      this.loadShaderResource("rendertype/triangle", ShaderType.VERTEX);
      this.loadShaderResource("rendertype/rounded_rect", ShaderType.FRAGMENT);
      this.loadShaderResource("rendertype/rounded_rect", ShaderType.VERTEX);
      this.loadShaderResource("rendertype/graphic_rounded", ShaderType.FRAGMENT);
      this.loadShaderResource("rendertype/graphic_rounded", ShaderType.VERTEX);
      this.loadShaderResource("rendertype/outline", ShaderType.FRAGMENT);
      this.loadShaderResource("rendertype/blur", ShaderType.FRAGMENT);
      this.loadShaderResource("rendertype/blur", ShaderType.VERTEX);
   }

   public void compilePipelines() {

      for (Iterator it = renderPipelineList.iterator(); it.hasNext(); ) {
         RenderPipeline renderPipeline5 = (RenderPipeline)it.next();
         RenderSystem.getDevice().precompilePipeline(renderPipeline5, this);
      }
   }

   private void preprocessAndRegisterShader(ShaderResource shaderResource) {
      GlslPreprocessor glslPreprocessor = ShaderManager.createPreprocessor(Globals.mc.getResourceManager().listResources("shaders", a -> {
         if (ShaderType.byLocation(a) == null && !a.getPath().endsWith(".glsl")) {
            return false;
         }

         return true;
      }), shaderResource.id());
      this.processAndStoreShader(shaderResource, glslPreprocessor);
   }

   @Override
   public String get(Identifier id, ShaderType shaderType) {
      Iterator it = this.shaderResourceMap.entrySet().iterator();

      while (it.hasNext()) {
         Entry entry;
         ShaderResource shaderResource;
         if ((shaderResource = (ShaderResource)(entry = (Entry)it.next()).getKey()).id().equals(id) && shaderResource.shaderType() == shaderType) {
            return (String)entry.getValue();
         }
      }

      return Globals.mc.getShaderManager().getShader(id, shaderType);
   }

   static {
   }

   public void loadShaderResource(String str, ShaderType shaderType) {
      String str2 = shaderType == ShaderType.FRAGMENT ? ".fsh" : ".vsh";
      Object[] args = new Object[]{str, null};
      args[1] = str2;
      this.registerShader(str, shaderType, PipelineManager.class.getResourceAsStream("/rusherhack/shaders/%s%s".formatted(args)));
   }

   public ShaderResource registerShader(String str, ShaderType shaderType, InputStream inputStream) {
      ShaderResource shaderResource = new ShaderResource(str, Identifier.fromNamespaceAndPath("rusherhack", str), new Resource(null, () -> inputStream), shaderType);
      this.preprocessAndRegisterShader(shaderResource);
      return shaderResource;
   }

   public PipelineManager() {
      renderPipelineList.clear();
      this.loadBuiltinShaders();
      renderPipelineList.add(RECT);
      renderPipelineList.add(renderPipeline);
      renderPipelineList.add(ELLIPSE);
      renderPipelineList.add(renderPipeline3);
      renderPipelineList.add(renderPipeline2);
      renderPipelineList.add(TRIANGLE);
      renderPipelineList.add(TRIANGLES);
      renderPipelineList.add(DEBUG_FILLED_BOX);
      renderPipelineList.add(DEBUG_FILLED_BOX_NO_DEPTH_TEST);
      renderPipelineList.add(DEBUG_QUADS);
      renderPipelineList.add(DEBUG_QUADS_NO_DEPTH_TEST);
      renderPipelineList.add(LINES_3D);
      renderPipelineList.add(renderPipeline4);
      renderPipelineList.add(BLUR_PIPELINE);
      renderPipelineList.add(CHAMS_ENTITY_TRANSLUCENT_THROUGH_WALLS);
      renderPipelineList.add(CHAMS_ENTITY_GLINT_THROUGH_WALLS);
   }

   public ShaderResource registerShaderWithPreprocessor(String str, ShaderType shaderType, InputStream inputStream, GlslPreprocessor glslPreprocessor) {
      ShaderResource shaderResource = new ShaderResource(str, Identifier.fromNamespaceAndPath("rusherhack", str), new Resource(null, () -> inputStream), shaderType);
      this.processAndStoreShader(shaderResource, glslPreprocessor);
      return shaderResource;
   }

   private void processAndStoreShader(ShaderResource shaderResource, GlslPreprocessor glslPreprocessor) {

      try {
         BufferedReader bufferedReader = shaderResource.Y().openAsReader();

         try {
            List list = glslPreprocessor.process(IOUtils.toString(bufferedReader));
            this.shaderResourceMap.put(shaderResource, String.join("", list));
         } catch (Throwable e) {
            if (bufferedReader != null) {
               try {
                  bufferedReader.close();
               } catch (Throwable e2) {
                  e.addSuppressed(e2);
                  throw e;
               }

               throw e;
            }

            throw e;
         }

         if (bufferedReader != null) {
            bufferedReader.close();
            return;
         }
      } catch (IOException e3) {
         Logger logger = RusherHackClient.logger;
         Object[] args = new Object[]{shaderResource.name(), null};
         args[1] = e3;
         logger.error("Failed to load {} shader source", args);
      }
   }

   public ShaderResource[] getShadersWithPrefix(String str) {
      return this.shaderResourceMap.keySet().stream().filter(a -> {
         ShaderResource shaderResource = a;
         return shaderResource.getName().startsWith(str);
      }).toArray(ShaderResource[]::new);
   }
}
