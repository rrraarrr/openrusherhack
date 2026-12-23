package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.IndexType;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.DynamicUniformStorage;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.screen.EventResizeDisplay;
import org.rusherhack.client.api.utils.BufferUtils;
import org.rusherhack.client.impl.module.client.DebugModule;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class BlurRenderer {
   public static BlurRenderer INSTANCE;
   private int vertexCount;
   private static final int VERTEX_SIZE_BYTES = 20;
   private final GpuSampler gpuSampler;
   private ByteBuffer indexBuffer;
   private ByteBuffer vertexBuffer = BufferUtils.create(20480);
   private final DynamicUniformStorage<BlurUniformData> dynamicUniformStorage;
   private final TextureTarget target2;
   private boolean drawing;
   private int indexCount;
   private final TextureTarget target1;

   public void copyTexture(RenderTarget renderTarget, RenderTarget renderTarget2) {
      RenderSystem.getDevice()
         .createCommandEncoder()
         .copyTextureToTexture(renderTarget.getColorTexture(), renderTarget2.getColorTexture(), 0, 0, 0, 0, 0, renderTarget.width, renderTarget.height);
   }

   public void blurPass(RenderTarget renderTarget, RenderTarget renderTarget2, float f, float f2) {
      boolean flag = false;
      if (this.drawing) {
         this.end();
      }

      if (this.indexCount > 0) {
         this.copyTexture(renderTarget, this.target2);
         VertexFormat vertexFormat = PipelineManager.vertexFormat;
         GpuBuffer gpuBuffer = PipelineManager.vertexFormat.uploadImmediateVertexBuffer(this.vertexBuffer.asReadOnlyBuffer());
         GpuBuffer gpuBuffer2 = vertexFormat.uploadImmediateIndexBuffer(this.indexBuffer.asReadOnlyBuffer());
         GpuBufferSlice gpuBufferSlice = this.dynamicUniformStorage.writeUniform(new BlurUniformData(renderTarget.width, renderTarget.height, f, f2));
         RenderPass renderPass = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "RusherHack Blur", this.target2.getColorTextureView(), OptionalInt.empty(), null, OptionalDouble.empty());

         try {
            renderPass.setPipeline(PipelineManager.BLUR_PIPELINE);
            renderPass.setUniform("BlurUniforms", gpuBufferSlice);
            renderPass.bindTexture("image", renderTarget.getColorTextureView(), this.gpuSampler);
            renderPass.setVertexBuffer(0, gpuBuffer);
            renderPass.setIndexBuffer(gpuBuffer2, IndexType.INT);
            renderPass.drawIndexed(0, 0, this.indexCount, 1);
         } catch (Throwable e) {
            Throwable t;
            label51: {
               RenderPass renderPass2 = renderPass;
               if (!flag) {
                  if (renderPass == null) {
                     throw e;
                  }

                  try {
                     renderPass2 = renderPass;
                  } catch (Throwable e2) {
                     t = e2;
                     break label51;
                  }
               }

               try {
                  renderPass2.close();
               } catch (Throwable e3) {
                  t = e3;
                  break label51;
               }

               t = e;
               if (!flag) {
                  throw e;
               }
            }

            Throwable t2 = t;
            e.addSuppressed(t2);
            throw e;
         }

         BlurRenderer blurRenderer;
         if (renderPass != null) {
            blurRenderer = this;
            renderPass.close();
         } else {
            blurRenderer = this;
         }

         blurRenderer.copyTexture(this.target2, renderTarget2);
         this.dynamicUniformStorage.endFrame();
      }
   }

   private int putVertex(float f, float f2) {
      this.ensureVertexCapacity(20);
      Window window = Globals.mc.getWindow();
      float f3 = f / window.getGuiScaledWidth();
      float f4 = 1.0F - f2 / window.getGuiScaledHeight();
      this.vertexBuffer.putFloat(f3 * 2.0F - 1.0F);
      this.vertexBuffer.putFloat(f4 * 2.0F - 1.0F);
      this.vertexBuffer.putFloat(0.0F);
      this.vertexBuffer.putFloat(f3);
      this.vertexBuffer.putFloat(f4);
      int n = this.vertexCount;
      this.vertexCount++;
      return n;
   }

   public void begin() {
      if (this.drawing) {
         throw new IllegalStateException("Already building blur geometry!");
      }

      this.drawing = true;
      this.vertexCount = 0;
      this.indexCount = 0;
      this.vertexBuffer.clear();
      this.indexBuffer.clear();
   }

   public BlurRenderer() {
      this.indexBuffer = BufferUtils.create(8192);
      this.drawing = false;
      this.vertexCount = 0;
      this.indexCount = 0;
      this.target1 = new TextureTarget("RusherHack Blur 1", Globals.mc.getWindow().getWidth(), Globals.mc.getWindow().getHeight(), false);
      this.target2 = new TextureTarget("RusherHack Blur 2", Globals.mc.getWindow().getWidth(), Globals.mc.getWindow().getHeight(), false);
      GpuDevice gpuDevice = RenderSystem.getDevice();
      this.gpuSampler = gpuDevice.createSampler(
         AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, 1, OptionalDouble.empty()
      );
      int n = new Std140SizeCalculator().putVec2().putVec2().get();
      this.dynamicUniformStorage = new DynamicUniformStorage<>("RusherHack Blur UBO", n, 1);
      RusherHackClient.eventBus.subscribe(this);
   }

   private void ensureIndexCapacity(int n) {
      if (this.indexBuffer.remaining() < n) {
         int n2 = this.indexBuffer.position();
         this.indexBuffer = BufferUtils.resize(this.indexBuffer, (int)(this.indexBuffer.capacity() * 1.5));
         this.indexBuffer.position(n2);
      }
   }

   public void applyBlur(int n) {
      this.applyBlur(Globals.mc.getMainRenderTarget(), n);
   }

   public void applyBlur(RenderTarget renderTarget, int n) {
      int n2 = 0;
      this.copyTexture(renderTarget, this.target1);

      for (int i = 0; n2 < n; n2 = i) {
         this.blurPass(this.target1, this.target1, 1.0F, 0.0F);
         i++;
         this.blurPass(this.target1, this.target1, 0.0F, 1.0F);
      }

      this.copyTexture(this.target1, renderTarget);
      DebugModule debugModule;
      if ((debugModule = RusherHackClient.rusherHackClient.getModuleManager().getModule(DebugModule.class)) != null && debugModule.isToggled()) {
         Screenshot.takeScreenshot(this.target1, a -> {
            NativeImage image = a;

            try {
               image.writeToFile(new File("blur-screenshot.png"));
            } catch (IOException e) {
               RusherHackClient.logger.error("Failed to save screenshot!", new Object[]{e});
            }
         });
         debugModule.setToggled(false);
      }
   }

   private void ensureVertexCapacity(int n) {
      if (this.vertexBuffer.remaining() < n) {
         int n2 = this.vertexBuffer.position();
         this.vertexBuffer = BufferUtils.resize(this.vertexBuffer, (int)(this.vertexBuffer.capacity() * 1.5));
         this.vertexBuffer.position(n2);
      }
   }

   @Subscribe
   private void onResizeDisplay(EventResizeDisplay event) {
      Window window = Globals.mc.getWindow();
      this.target1.resize(window.getWidth(), window.getHeight());
      this.target2.resize(window.getWidth(), window.getHeight());
   }

   private void putIndices(int... ints) {
      this.ensureIndexCapacity(4 * ints.length);
      int n = ints.length;

      for (int i = 0; i < n; ) {
         int n2 = ints[i];
         this.indexBuffer.putInt(n2);
         i++;
         this.indexCount++;
      }
   }

   public void end() {
      this.drawing = false;
      this.vertexBuffer.flip();
      this.indexBuffer.flip();
   }

   public void addRect(float f, float f2, float f3, float f4) {
      int n = this.putVertex(f, f2);
      int n2 = this.putVertex(f, f4);
      int n3 = this.putVertex(f3, f2);
      int n4 = this.putVertex(f3, f4);
      int[] ints = new int[]{n, 0, 0, 0, 0, 0};
      ints[1] = n2;
      ints[2] = n3;
      ints[3] = n2;
      ints[4] = n3;
      ints[5] = n4;
      this.putIndices(ints);
   }
}
