package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.impl.auth.AltManager;
import org.rusherhack.client.impl.gui.window.AltManagerWindow;
import org.rusherhack.client.impl.util.MainMenuShaderPreprocessor;
import org.rusherhack.client.impl.util.MainMenuShaderUniforms;
import org.rusherhack.client.impl.module.client.Windows;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.AutoStorageIndexBuffer;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.IndexType;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.awt.Color;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Random;
import net.minecraft.IdentifierException;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.DynamicUniformStorage;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.gui.IMixinScreen;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventQuit$Reason;
import org.rusherhack.client.api.events.client.screen.EventResizeDisplay;
import org.rusherhack.client.api.events.client.screen.EventScreen$BuildButtons;
import org.rusherhack.client.api.events.client.screen.EventScreen$Initialize;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.setting.ModeSetting;
import org.rusherhack.client.api.utils.InputUtils;
import org.rusherhack.client.impl.events.game.render.EventRenderPanorama;
import org.rusherhack.client.impl.render.ShaderResource;
import org.rusherhack.client.impl.render.Renderer2DImpl;
import org.rusherhack.client.impl.render.PipelineManager;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class MainMenuModule extends Module {
   private static final File file = new File(RusherHackClient.file2, "shaders");
   private final BooleanSetting shader;
   public static MainMenuModule INSTANCE;
   private GpuBuffer gpuBuffer;
   private static final Snippet snippet = RenderPipeline.builder(new Snippet[]{RenderPipelines.MATRICES_PROJECTION_SNIPPET})
      .withCull(false)
      .withVertexShader(Identifier.fromNamespaceAndPath("rusherhack", "rendertype/passthrough"))
      .withVertexFormat(DefaultVertexFormat.POSITION, Mode.QUADS)
      .withUniform("MainMenuUniforms", UniformType.UNIFORM_BUFFER)
      .buildSnippet();
   private final DynamicUniformStorage<MainMenuShaderUniforms> dynamicUniformStorage;
   private final BooleanSetting randomize;
   private static final File file2 = new File(file, "mainmenu");
   private IndexType indexType;
   private boolean needsRebuild;
   private final BooleanSetting realmsButton;
   private GpuBuffer gpuBuffer2;
   private final BooleanSetting altManager;
   private final ModeSetting<ShaderResource> selectedShader;
   private final HashMap<ShaderResource, RenderPipeline> shaderResourceMap;
   public static long shaderStartTime = System.currentTimeMillis();
   private Button button;

   public MainMenuModule() {
      super("MainMenu", "Customizations to the game's main menu", ModuleCategory.CLIENT);
      Setting[] settings = new Setting[0];

      this.shader = new BooleanSetting("Shader", true);
      this.randomize = new BooleanSetting("Randomize", true);
      this.selectedShader = new ModeSetting<>("SelectedShader", null);
      this.altManager = new BooleanSetting("AltManager", true);
      this.realmsButton = new BooleanSetting("RealmsButton", true);
      this.shaderResourceMap = new HashMap<>();
      this.needsRebuild = true;
      int n = new Std140SizeCalculator().putFloat().putVec2().putVec2().get();
      this.dynamicUniformStorage = new DynamicUniformStorage<>("RusherHack MainMenu UBO", n, 1);
      this.gpuBuffer = null;
      this.gpuBuffer2 = null;
      this.indexType = null;
      this.button = null;
      INSTANCE = this;
      File file3 = new File(new File(RusherHackClient.file2, "shaders"), "mainmenu");
      MainMenuModule mainMenuModule;
      if (!this.ensureShadersExist()) {
         mainMenuModule = this;
         this.shader.setValue(false);
         this.shader.setHidden(true);
      } else {
         File[] files;
         int n2 = (files = file3.listFiles((a, b) -> {
            String str = b;
            return str.endsWith(".fsh");
         })).length;

         for (int i = 0; i < n2; i++) {
            File file4 = files[i];

            try {
               String str2 = file4.getName().substring(0, file4.getName().length() - 4);
               ShaderResource shaderResource = PipelineManager.INSTANCE.registerShaderWithPreprocessor("mainmenu/" + str2, ShaderType.FRAGMENT, new FileInputStream(file4), new MainMenuShaderPreprocessor(this));
               this.selectedShader.addOption(shaderResource);
               ModeSetting modeSetting = this.selectedShader;
               if (settings == null) {
                  return;
               }

               label33: {
                  if (settings != null) {
                     if (this.selectedShader.getValue() != null) {
                        break label33;
                     }

                     modeSetting = this.selectedShader;
                  }

                  modeSetting.setValue(shaderResource);
               }

               RenderPipeline renderPipeline = RenderPipeline.builder(new Snippet[]{snippet})
                  .withFragmentShader(Identifier.fromNamespaceAndPath("rusherhack", shaderResource.getName()))
                  .withLocation(Identifier.fromNamespaceAndPath("rusherhack", "pipelines/" + shaderResource.getName()))
                  .build();
               PipelineManager.renderPipelineList.add(renderPipeline);
               this.shaderResourceMap.put(shaderResource, renderPipeline);
            } catch (FileNotFoundException | IdentifierException e) {
               ILogger logger = this.getLogger();
               Object[] args = new Object[]{file4.getName(), null};
               args[1] = e;
               logger.error("Failed to load shader: {0}", args);
            }
         }

         mainMenuModule = this;
      }

      mainMenuModule.shader.addSubSettings(this.randomize, this.selectedShader);
      this.registerSettings(this.shader, this.altManager, this.realmsButton);
      this.selectedShader.onChange(a2 -> this.selectShader(false));
   }

   static {
   }

   private boolean ensureShadersExist() {
if (file2.isDirectory()) {
   return true;
}
if (file.exists() && file.isDirectory()) {
   file2.mkdirs();
   for (File f : file.listFiles()) {
      if (f.getName().endsWith(".fsh")) {
         f.renameTo(new File(file2, f.getName()));
      }
   }
   return true;
}
boolean created = file2.mkdirs();
try {
   java.net.URI uri = java.net.URI.create("https://rusherhack.net/files/default_mainmenu_shaders.zip");
   try (java.io.InputStream is = org.rusherhack.client.api.utils.WebUtils.sendCheckedGetRequest(uri, java.net.http.HttpResponse.BodyHandlers.ofInputStream()).body();
        java.util.zip.ZipInputStream zis = new java.util.zip.ZipInputStream(is)) {
      java.util.zip.ZipEntry entry;
      while ((entry = zis.getNextEntry()) != null) {
         org.rusherhack.core.utils.IOUtils.writeToFile(new File(file2, entry.getName()), zis);
         zis.closeEntry();
      }
   }
   return created;
} catch (Exception e) {
   this.getLogger().warn("Failed to download default main menu shaders: ", new Object[]{e});
   return false;
}
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      if (event.getReason() == EventQuit$Reason.DISCONNECT) {
         this.needsRebuild = true;
      }
   }

   private void selectShader(boolean flag) {
      ArrayList list;
      if ((list = this.selectedShader.getOptions()).isEmpty()) {
         this.shader.setValue(false);
      } else {
         if (flag && (Boolean)this.randomize.getValue()) {
            this.selectedShader.setValue((ShaderResource)list.get(new Random().nextInt(list.size())));
         }
      }
   }

   @Subscribe
   private void onResizeDisplay(EventResizeDisplay event) {
      this.needsRebuild = true;
   }

   @Subscribe
   private void onScreenInitialize(EventScreen$Initialize initialize) {
      if (initialize.getScreen() instanceof TitleScreen) {
         shaderStartTime = System.currentTimeMillis();
         this.needsRebuild = true;
         this.selectShader(true);
      }
   }

   @Subscribe
   private void onRenderPanorama(EventRenderPanorama event) {
      MeshData meshData = null;
      Throwable t = null;
      Throwable t2 = null;
      Setting[] settings = new Setting[0];
      if ((Boolean)this.shader.getValue()) {
         event.setCancelled(true);
         int n = Globals.mc.getWindow().getGuiScaledWidth();
         int n2 = Globals.mc.getWindow().getGuiScaledHeight();
         Renderer2DImpl.renderer2DImpl.begin(event.getGuiGraphics());
         Renderer2DImpl.renderer2DImpl.drawRectangle(0.0, 0.0, n, n2, 0);
         Renderer2DImpl.renderer2DImpl.end();
         RenderPipeline renderPipeline;
         if ((renderPipeline = this.shaderResourceMap.get(this.selectedShader.getValue())) == null) {
            event.getGuiGraphics().drawString(Globals.mc.font, "Failed to load shader: " + this.selectedShader.getValue().getId(), 50, 50, Color.RED.getRGB());
         } else {
            if (this.needsRebuild || this.gpuBuffer == null || this.gpuBuffer2 == null) {
               this.needsRebuild = false;
               VertexFormat vertexFormat = renderPipeline.getVertexFormat();
               ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(4 * vertexFormat.getVertexSize());

               ByteBufferBuilder byteBufferBuilder2;
               label134: {
                  try {
                     BufferBuilder bufferBuilder;
                     (bufferBuilder = new BufferBuilder(byteBufferBuilder, Mode.QUADS, vertexFormat)).addVertex(0.0F, 0.0F, 0.0F);
                     bufferBuilder.addVertex(n, 0.0F, 0.0F);
                     bufferBuilder.addVertex(n, n2, 0.0F);
                     bufferBuilder.addVertex(0.0F, n2, 0.0F);
                     MeshData meshData2 = bufferBuilder.buildOrThrow();

                     label126: {
                        try {
                           this.gpuBuffer = vertexFormat.uploadImmediateVertexBuffer(meshData2.vertexBuffer());
                           if (meshData2.indexBuffer() == null) {
                              meshData = meshData2;
                              AutoStorageIndexBuffer autoStorageIndexBuffer;
                              AutoStorageIndexBuffer autoStorageIndexBuffer2 = autoStorageIndexBuffer = RenderSystem.getSequentialBuffer(meshData2.drawState().mode());
                              this.gpuBuffer2 = autoStorageIndexBuffer.getBuffer(meshData2.drawState().indexCount());
                              this.indexType = autoStorageIndexBuffer2.type();
                              break label126;
                           }

                           this.gpuBuffer2 = vertexFormat.uploadImmediateIndexBuffer(meshData2.indexBuffer());
                           this.indexType = meshData2.drawState().indexType();
                        } catch (Throwable e) {
                           label149: {
                              MeshData meshData3 = meshData2;
                              if (settings != null) {
                                 if (meshData2 == null) {
                                    throw e;
                                 }

                                 try {
                                    meshData3 = meshData2;
                                 } catch (Throwable e2) {
                                    t = e2;
                                    break label149;
                                 }
                              }

                              try {
                                 meshData3.close();
                              } catch (Throwable e3) {
                                 t = e3;
                                 break label149;
                              }

                              t = e;
                              if (settings != null) {
                                 throw e;
                              }
                           }

                           Throwable t3 = t;
                           e.addSuppressed(t3);
                           throw e;
                        }

                        meshData = meshData2;
                     }

                     if (meshData != null) {
                        byteBufferBuilder2 = byteBufferBuilder;
                        meshData2.close();
                        break label134;
                     }
                  } catch (Throwable e4) {
                     label150: {
                        byteBufferBuilder2 = byteBufferBuilder;
                        if (settings != null) {
                           if (byteBufferBuilder == null) {
                              throw e4;
                           }

                           try {
                              byteBufferBuilder2 = byteBufferBuilder;
                           } catch (Throwable e5) {
                              t2 = e5;
                              break label150;
                           }
                        }

                        try {
                           byteBufferBuilder2.close();
                        } catch (Throwable e6) {
                           t2 = e6;
                           break label150;
                        }

                        t2 = e4;
                        if (settings != null) {
                           throw e4;
                        }
                     }

                     Throwable t4 = t2;
                     e4.addSuppressed(t4);
                     throw e4;
                  }

                  byteBufferBuilder2 = byteBufferBuilder;
               }

               if (byteBufferBuilder2 != null) {
                  byteBufferBuilder.close();
               }
            }

            RenderTarget renderTarget = Globals.mc.getMainRenderTarget();
            GpuBufferSlice gpuBufferSlice = this.dynamicUniformStorage
               .writeUniform(
                  new MainMenuShaderUniforms(
                     (float)(System.currentTimeMillis() - shaderStartTime) / 1000.0F,
                     Globals.mc.getWindow().getWidth(),
                     Globals.mc.getWindow().getHeight(),
                     (float)InputUtils.getMouseX() / n,
                     (float)InputUtils.getMouseY() / n2
                  )
               );
            GpuBufferSlice gpuBufferSlice2 = RenderSystem.getDynamicUniforms()
               .writeTransform(new Matrix4f().setTranslation(0.0F, 0.0F, -11000.0F), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f());
            RenderPass renderPass = RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(
                  () -> "RusherHack MainMenu Shader",
                  renderTarget.getColorTextureView(),
                  OptionalInt.empty(),
                  renderTarget.useDepth ? renderTarget.getDepthTextureView() : null,
                  OptionalDouble.empty()
               );

            try {
               renderPass.setPipeline(renderPipeline);
               RenderSystem.bindDefaultUniforms(renderPass);
               renderPass.setUniform("DynamicTransforms", gpuBufferSlice2);
               renderPass.setUniform("MainMenuUniforms", gpuBufferSlice);
               renderPass.setVertexBuffer(0, this.gpuBuffer);
               renderPass.setIndexBuffer(this.gpuBuffer2, this.indexType);
               renderPass.drawIndexed(0, 0, 6, 1);
            } catch (Throwable e7) {
               Throwable t5;
               label151: {
                  RenderPass renderPass2 = renderPass;
                  if (settings != null) {
                     if (renderPass == null) {
                        throw e7;
                     }

                     try {
                        renderPass2 = renderPass;
                     } catch (Throwable e8) {
                        t5 = e8;
                        break label151;
                     }
                  }

                  try {
                     renderPass2.close();
                  } catch (Throwable e9) {
                     t5 = e9;
                     break label151;
                  }

                  t5 = e7;
                  if (settings != null) {
                     throw e7;
                  }
               }

               Throwable t6 = t5;
               e7.addSuppressed(t6);
               throw e7;
            }

            MainMenuModule mainMenuModule;
            if (renderPass != null) {
               mainMenuModule = this;
               renderPass.close();
            } else {
               mainMenuModule = this;
            }

            mainMenuModule.dynamicUniformStorage.endFrame();
         }
      }
   }

   @Subscribe
   private void onScreenBuildButtons(EventScreen$BuildButtons buildButtons) {
      Screen screen;
      if ((screen = buildButtons.getScreen()) instanceof TitleScreen) {
         TitleScreen titleScreen = (TitleScreen)screen;
         buildButtons.getElements().remove(this.button);
         Globals.mc.getWindow().getGuiScaledWidth();
         Button button2 = null;
         Iterator it = buildButtons.getElements().iterator();

         label51:
         while (true) {
            for (Iterator it2 = it; it2.hasNext(); it2 = it) {
               Renderable renderable;
               if (!((renderable = (Renderable)it.next()) instanceof Button)) {
                  continue label51;
               }

               Button button3;
               if (!(button3 = (Button)renderable).getMessage().getString().equals(Component.translatable("menu.online").getString())) {
                  if (button2 != null && (Boolean)this.altManager.getValue() && (Boolean)this.realmsButton.getValue()) {
                     button3.setY(button3.getY() + button2.getHeight() + 4);
                  }
                  continue label51;
               }

               button2 = button3;
            }

            int n = 0;
            if (button2 == null) {
               return;
            }

            MainMenuModule mainMenuModule;
            if (!(Boolean)this.realmsButton.getValue()) {
               ((IMixinScreen)titleScreen).invokeRemoveWidget(button2);
               mainMenuModule = this;
               n = button2.getY();
            } else {
               if ((Boolean)this.altManager.getValue()) {
                  n = button2.getY() + button2.getHeight() + 4;
               }

               mainMenuModule = this;
            }

            if ((Boolean)mainMenuModule.altManager.getValue()) {
               this.button = Button.builder(Component.literal("RusherHack Account Manager"), a -> {
                  Windows.INSTANCE.toggle();
                  this.setDrawn(false);
                  RusherHackAPI.getWindowManager().moveToTop(AltManagerWindow.INSTANCE);
               }).size(button2.getWidth(), button2.getHeight()).pos(button2.getX(), n).build();
               ((IMixinScreen)titleScreen).invokeAddRenderableWidget(this.button);
            }

            return;
         }
      }
   }
}
