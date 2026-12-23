package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.gui.component.EspTargetGroup;
import org.rusherhack.client.impl.module.client.ColorsModule;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.util.EspBlockEntityTarget;
import org.rusherhack.client.impl.util.EspChunkProcessor;
import org.rusherhack.client.impl.util.EspEntityTarget;
import org.rusherhack.client.impl.util.IEspTarget;
import org.rusherhack.client.impl.util.enums.EspChunkRenderMode;
import org.rusherhack.client.impl.util.enums.ShaderRenderPattern;
import org.rusherhack.client.impl.module.client.CustomFont;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap.Entry;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.render.IMixinGameRenderer;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.events.world.EventChunk$Unload;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.render.graphic.TextureGraphic;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.system.Colors$ColorMode;
import org.rusherhack.client.api.utils.EntityUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.render.MergedBoxFace;
import org.rusherhack.client.impl.render.ChamsShaderManager;
import org.rusherhack.client.impl.render.MergedBoxData;
import org.rusherhack.client.impl.render.Renderer3DImpl;
import org.rusherhack.client.impl.render.BoxCluster;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.MathUtils;
import org.rusherhack.core.utils.Timer;

public final class ESP extends ToggleableModule {
   private final NullSetting targets = new NullSetting("Targets");
   public final BooleanSetting storages = new BooleanSetting("Storages", true);
   private final NumberSetting<Float> scale = new NumberSetting<>("Scale", 1.0F, 0.1F, 2.0F);
   private final NumberSetting<Double> numberSetting;
   private final NumberSetting<Integer> opacity3;
   public final List<BlockPos> blockPosList;
   private final BooleanSetting fill = new BooleanSetting("Fill", "Fill the inside of the object", false);
   public final EnumSetting<Colors$ColorMode> colorMode = new EnumSetting<>("ColorMode", Colors$ColorMode.STATIC);
   public final BooleanSetting itemFrames = new BooleanSetting("ItemFrames", false);
   private final NumberSetting<Integer> width2;
   private final BooleanSetting chests = new BooleanSetting("Chests", true);
   private final BooleanSetting customFont = new BooleanSetting("CustomFont", true);
   private final List<IEspTarget> iEspTargetList;
   private final BooleanSetting light = new BooleanSetting("Light", "Shows what blocks mobs can spawn on", false);
   private final BooleanSetting rainbowGradient = new BooleanSetting("RainbowGradient", false);
   private final ColorSetting color = new ColorSetting("Color", Color.GREEN);
   public final BooleanSetting vertical;
   private final NumberSetting<Integer> level = new NumberSetting<>("Level", "Light level position needs to be at", 0, 0, 7);
   private final BooleanSetting entities = new BooleanSetting("Entities", true);
   public final NumberSetting<Integer> minHeight = new NumberSetting<>("MinHeight", 8, 2, 128).incremental(2.0);
   private final NullSetting imageSettings = new NullSetting("Image Settings").setVisibility(() -> !(this.mode.getValue() != ESPMode.IMAGE && this.mode2.getValue() != ESPMode.IMAGE));
   private final BooleanSetting throughWalls = new BooleanSetting("ThroughWalls", "Show light levels through walls", true);
   private final NumberSetting<Integer> opacity = new NumberSetting<>("Opacity", 50, 0, 255).setVisibility(() -> this.render.getValue() == EspChunkRenderMode.QUADS);
   public final EnumSetting<Colors$ColorMode> colorMode2 = new EnumSetting<>("ColorMode", Colors$ColorMode.STATIC);
   private final NullSetting shaderSettings = new NullSetting("Shader Settings").setVisibility(() -> !(this.mode.getValue() != ESPMode.SHADER && this.mode2.getValue() != ESPMode.SHADER));
   public boolean tunnelNeedsRefresh;
   private final NumberSetting<Float> thickness = new NumberSetting<>("Thickness", 2.5F, 1.0F, 5.0F).incremental(0.1F);
   private final NumberSetting<Integer> opacity2 = new NumberSetting<>("Opacity", 60, 0, 255);
   private final BooleanSetting dispensers = new BooleanSetting("Dispensers", true);
   private final NullSetting boxSettings = new NullSetting("Box Settings").setVisibility(() -> !(this.mode.getValue() != ESPMode.BOX && this.mode2.getValue() != ESPMode.BOX));
   private final Timer timer = new Timer();
   private final EnumSetting<ShaderRenderPattern> filling = new EnumSetting<>("Filling", "How the inside of the object should be filled", ShaderRenderPattern.FLAT);
   private final BooleanSetting lines = new BooleanSetting("Lines", true).setVisibility(() -> this.render.getValue() == EspChunkRenderMode.QUADS);
   private final BooleanSetting enderChests = new BooleanSetting("EnderChests", true);
   private final BooleanSetting shulkerBoxes = new BooleanSetting("ShulkerBoxes", true);
   private final Object2BooleanMap<Vec3> spawnableBlocks;
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final NullSetting cSGOSettings = new NullSetting("CSGO Settings").setVisibility(() -> !(this.mode.getValue() != ESPMode.CSGO && this.mode2.getValue() != ESPMode.CSGO));
   public final NumberSetting<Double> numberSetting2;
   private final BooleanSetting outline = new BooleanSetting("Outline", true);
   private final BooleanSetting square = new BooleanSetting("Square", false);
   private final BooleanSetting fade = new BooleanSetting("Fade", "Fade the outline", false);
   private final BooleanSetting furnaces = new BooleanSetting("Furnaces", true);
   public final NumberSetting<Integer> strictness;
   private TextureGraphic textureGraphic;
   private final BooleanSetting outline2 = new BooleanSetting("Outline", "Outline the object", true);
   private final NumberSetting<Float> scale2 = new NumberSetting<>("Scale", 1.0F, 0.5F, 10.0F).incremental(0.1F);
   private final ChamsShaderManager chamsShaderManager;
   private final NumberSetting<Float> lineWidth = new NumberSetting<>("LineWidth", 1.0F, 0.5F, 3.0F).incremental(0.1F);
   public final BooleanSetting tunnels;
   private final BooleanSetting barrels = new BooleanSetting("Barrels", true);
   private final BooleanSetting itemNames = new BooleanSetting("ItemNames", false);
   public static ESP INSTANCE;
   private final BooleanSetting hoppers = new BooleanSetting("Hoppers", true);
   public final HashMap<ChunkPos, BoxCluster> chunkPosMap;
   private final EnumSetting<ESPMode> mode = new EnumSetting<>("Mode", ESPMode.SHADER);
   public final EnumSetting<EspChunkRenderMode> render = new EnumSetting<>("Render", EspChunkRenderMode.QUADS);
   private final NumberSetting<Float> width = new NumberSetting<>("Width", 1.0F, 0.1F, 5.0F).incremental(0.1);
   private final EnumSetting<ESPMode> mode2 = new EnumSetting<>("Mode", ESPMode.SHADER);
   private final BooleanSetting fill2 = new BooleanSetting("Fill", true);
   private final BooleanSetting others = new BooleanSetting("Others", false);
   private final BooleanSetting outline3 = new BooleanSetting("Outline", true);

   @Subscribe(stage = Stage.POST)
   private void onRender2D(EventRender2D event) {
      this.iEspTargetList.clear();
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.spawnableBlocks.clear();
      this.blockPosList.clear();
      this.chunkPosMap.clear();
   }

   @Override
   public String getMetadata() {
      Object[] args = new Object[]{this.mode.getDisplayValue(), null};
      args[1] = this.mode2.getDisplayValue();
      return String.format("%s, %s", args);
   }

   private boolean shouldRenderEntity(Entity entity) {
      return Globals.mc.player.distanceTo(entity) > this.numberSetting.getValue() ? false : this.collapsibleSettingGroup.matches(entity);
   }

   public static Matrix4f getProjectionMatrix(float f) {
      IMixinGameRenderer gameRenderer = (IMixinGameRenderer)Globals.mc.gameRenderer;
      Camera camera = Globals.mc.gameRenderer.getMainCamera();
      float f2 = Math.max(gameRenderer.invokeGetFov(camera, f, true), Globals.mc.options.fov().get().intValue());
      return Globals.mc.gameRenderer.getProjectionMatrix(f2);
   }

   @Subscribe
   private void onRender2D2(EventRender2D event) {
      IRenderer2D renderer = RusherHackAPI.getRenderer2D();
      GuiGraphics graphics = event.getGraphics();
      Matrix3x2fStack pose = event.getMatrixStack();
      if ((Boolean)this.itemNames.getValue()) {
         IFontRenderer font = this.customFont.getValue() ? CustomFont.INSTANCE.getCustomFontRenderer() : CustomFont.INSTANCE.getVanillaFontRenderer();
         float value = this.scale.getValue();
         renderer.begin(graphics, font);
         Iterator it = Lists.reverse(WorldUtils.getEntitiesSorted()).iterator();

         label128:
         while (true) {
            Iterator it2 = it;

            while (it2.hasNext()) {
               Entity entity;
               if (!((entity = (Entity)it.next()) instanceof ItemEntity)) {
                  continue label128;
               }

               ItemEntity itemEntity;
               String str = EntityUtils.getNameForEntity(itemEntity = (ItemEntity)entity);
               Vec2 vec2;
               if ((vec2 = Renderer3DImpl.renderer3DImpl.projectToScreen(EntityUtils.interpolateEntityVec(itemEntity, event.getPartialTicks()))) == null) {
                  it2 = it;
               } else {
                  pose.pushMatrix();
                  pose.translate((float)(vec2.x - font.getStringWidth(str) * value / 2.0), vec2.y);
                  pose.scale(value, value);
                  font.drawString(str, 0.0, 0.0, Color.WHITE.getRGB());
                  pose.popMatrix();
                  it2 = it;
               }
            }

            renderer.end();
            break;
         }
      }

      boolean flag = (Boolean)this.entities.getValue() && this.mode.getValue() == ESPMode.CSGO;

      boolean flag2 = flag;
      if ((Boolean)this.storages.getValue() && this.mode2.getValue() == ESPMode.CSGO) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag3 = flag;
      if ((Boolean)this.entities.getValue() && this.mode.getValue() == ESPMode.IMAGE) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag4 = flag;
      if ((Boolean)this.storages.getValue() && this.mode2.getValue() == ESPMode.IMAGE) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag5 = flag;
      if (flag2 || flag3 || flag4 || flag5) {
         renderer.begin(graphics);
         Iterator it3 = this.iEspTargetList.iterator();

         label98:
         while (true) {
            Iterator it4 = it3;

            while (it4.hasNext()) {
               IEspTarget espTarget = (IEspTarget)it3.next();
               float[] floats;
               if ((floats = this.projectBoundingBox(espTarget.getBox(), Globals.mc.getWindow().getGuiScaledWidth(), Globals.mc.getWindow().getGuiScaledHeight())) == null) {
                  it4 = it3;
               } else {
                  boolean flag6 = espTarget instanceof EspEntityTarget ? flag4 : flag5;
                  boolean flag7 = espTarget instanceof EspEntityTarget ? flag2 : flag3;
                  float f = floats[2];
                  float f2 = floats[3];
                  float f3 = floats[0];
                  float f4 = floats[1];
                  float f5 = f3 - f;
                  float f6 = f4 - f2;
                  if (!flag6) {
                     if (!flag7) {
                        continue label98;
                     }

                     label86: {
                        if ((Boolean)this.square.getValue()) {
                           if (f5 > f6) {
                              float f7 = f5 - f6;
                              f2 -= f7 / 2.0F;
                              f6 = f5;
                              break label86;
                           }

                           if (f6 > f5) {
                              float f8 = f6 - f5;
                              f -= f8 / 2.0F;
                              f5 = f6;
                           }
                        }
                     }

                     int color2 = espTarget.getColor();
                     if ((Boolean)this.outline3.getValue()) {
                        renderer.drawRectangleOutline(
                           f - 0.5, f2 - 0.5, f5 + 1.0F, f6 + 1.0F, this.thickness.getValue() / 2.0F + 1.0F, Color.BLACK.getRGB()
                        );
                     }

                     renderer.drawRectangleOutline(f, f2, f5, f6, this.thickness.getValue() / 2.0F, color2);
                     continue label98;
                  }

                  float f9 = MathUtils.clamp(Math.max(f5 / 2.0F, f6), 10.0F, Globals.mc.getWindow().getGuiScaledHeight() / 2.0F)
                     * this.scale2.getValue();
                  Vec2 vec22;
                  if ((vec22 = Renderer3DImpl.renderer3DImpl.projectToScreen(espTarget.getCenter())) != null) {
                     renderer.drawGraphicRectangle(this.textureGraphic, vec22.x - f9 / 2.0F, vec22.y - f9, f9, f9);
                     continue label98;
                  }

                  it4 = it3;
               }
            }

            renderer.end();
            return;
         }
      }
   }

   private boolean shouldRenderBlockEntity(BlockEntity blockEntity) {
      if (!(blockEntity instanceof TheEndPortalBlockEntity)
         && !(blockEntity instanceof TheEndGatewayBlockEntity)
         && !(blockEntity instanceof CampfireBlockEntity)
         && !(blockEntity instanceof LecternBlockEntity)) {
         if (Globals.mc.player.position().distanceTo(Vec3.atCenterOf(blockEntity.getBlockPos())) > this.numberSetting2.getValue()) {
            return false;
         } else if (blockEntity instanceof ChestBlockEntity) {
            return (Boolean)this.chests.getValue();
         } else if (blockEntity instanceof EnderChestBlockEntity) {
            return (Boolean)this.enderChests.getValue();
         } else if (blockEntity instanceof ShulkerBoxBlockEntity) {
            return (Boolean)this.shulkerBoxes.getValue();
         } else if (blockEntity instanceof BarrelBlockEntity) {
            return (Boolean)this.barrels.getValue();
         } else if (blockEntity instanceof DispenserBlockEntity) {
            return (Boolean)this.dispensers.getValue();
         } else if (blockEntity instanceof AbstractFurnaceBlockEntity) {
            return (Boolean)this.furnaces.getValue();
         } else {
            return blockEntity instanceof HopperBlockEntity ? (Boolean)this.hoppers.getValue() : (Boolean)this.others.getValue();
         }
      } else {
         return false;
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if ((Boolean)this.light.getValue() && this.timer.passed(200.0)) {
         this.spawnableBlocks.clear();
         BlockPos pos;
         Iterator it = BlockPos.betweenClosed((pos = Globals.mc.getCameraEntity().blockPosition()).offset(-16, -16, -16), pos.offset(16, 16, 16))
            .iterator();

         label61:
         while (true) {
            Iterator it2 = it;

            while (it2.hasNext()) {
               BlockPos pos2 = (BlockPos)it.next();
               BlockState state = Globals.mc.level.getBlockState(pos2);
               if (!Globals.mc.level.getBlockState(pos2.above()).isAir()) {
                  continue label61;
               }

               if (state.getBlock() == Blocks.BEDROCK) {
                  it2 = it;
               } else if (state.getBlock() instanceof SlabBlock && state.getValue(SlabBlock.TYPE) != SlabType.TOP) {
                  it2 = it;
               } else if (state.getBlock() instanceof StairBlock && state.getValue(StairBlock.HALF) != Half.TOP) {
                  it2 = it;
               } else {
                  if (state.propagatesSkylightDown()) {
                     continue label61;
                  }

                  if (state.getCollisionShape(Globals.mc.level, pos2) != Shapes.block()) {
                     it2 = it;
                  } else if (Globals.mc.level.getBiome(pos2).is(Biomes.MUSHROOM_FIELDS)) {
                     it2 = it;
                  } else {
                     if ((Boolean)this.throughWalls.getValue() || !RaycastHelper.isObstructed(Vec3.upFromBottomCenterOf(pos2, 1.0))) {
                        Vec3 vec = Vec3.atLowerCornerWithOffset(pos2, 0.0, 1.0, 0.0);
                        if (Globals.mc.level.getRawBrightness(pos2.above(), 0) <= this.level.getValue()) {
                           this.spawnableBlocks.put(vec, true);
                        } else if (Globals.mc.level.getBrightness(LightLayer.BLOCK, pos2.above()) <= this.level.getValue()) {
                           this.spawnableBlocks.put(vec, false);
                        }
                        continue label61;
                     }

                     it2 = it;
                  }
               }
            }

            this.timer.reset();
            break;
         }
      }
   }

   @Subscribe
   private void onChunkUnload(EventChunk$Unload unload) {
      try {
         ChunkPos chunkPos = unload.getChunkPos();
         INSTANCE.blockPosList.removeIf(a -> {
            BlockPos pos = a;
            if (SectionPos.blockToSectionCoord(pos.getX()) == chunkPos.x && SectionPos.blockToSectionCoord(pos.getZ()) == chunkPos.z) {
               return true;
            } else {
               return false;
            }
         });
         BoxCluster boxCluster;
         if ((boxCluster = this.chunkPosMap.remove(chunkPos)) != null) {
            boxCluster.clear();
            return;
         }
      } catch (Throwable e) {
         ILogger logger = this.getLogger();
         logger.error("Tunnel ESP error!", new Object[]{e});
      }
   }

   private void renderTunnels(IRenderer3D renderer, PoseStack poseStack, Frustum frustum, Vec3 vec, float f) {
      int color2 = this.color.getValueRGB();
      float value = this.lineWidth.getValue();
      if (this.render.getValue().equals(EspChunkRenderMode.LINES)) {
         renderer.begin(poseStack);
         Iterator it = this.blockPosList.iterator();

         while (it.hasNext()) {
            BlockPos pos = (BlockPos)it.next();
            double d = Math.sqrt(Globals.mc.player.distanceToSqr(pos.getX(), Globals.mc.player.getY(), pos.getZ()));
            int n = Globals.mc.options.renderDistance().get();
            if (d > (n + 1) * 16) {
               this.blockPosList.remove(pos);
            } else {
               AABB box = Shapes.box(0.0, 0.0, 0.0, 1.0, 2.0, 1.0).bounds().move(pos);
               if (!frustum.isVisible(box)) {
               } else {
                  double x = pos.getX();
                  double y = pos.getY();
                  double z = pos.getZ();
                  renderer.drawLine(x, y, z, x + 1.0, y + 2.0, z + 1.0, value, color2);
                  renderer.drawLine(x + 1.0, y, z + 1.0, x, y + 2.0, z, value, color2);
                  renderer.drawLine(x + 1.0, y, z, x, y + 2.0, z + 1.0, value, color2);
                  renderer.drawLine(x, y, z + 1.0, x + 1.0, y + 2.0, z, value, color2);
               }
            }
         }

         renderer.end();
      } else {
         int n2 = ColorUtils.transparency(color2, this.opacity.getValue() / 2);
         renderer.begin(poseStack);
         Iterator it2 = WorldUtils.getChunks().iterator();

         label60:
         while (true) {
            Iterator it3 = it2;

            while (it3.hasNext()) {
               LevelChunk levelChunk = (LevelChunk)it2.next();
               BoxCluster boxCluster;
               if ((boxCluster = this.chunkPosMap.get(levelChunk.getPos())) == null) {
                  it3 = it2;
               } else {
                  AABB box2 = Shapes.box(0.0, 0.0, 0.0, 16.0, 256.0, 16.0)
                     .bounds()
                     .move(levelChunk.getPos().getMinBlockX(), levelChunk.getMinY(), levelChunk.getPos().getMinBlockZ());
                  if (frustum.isVisible(box2)) {
                     Iterator it4;
                     it3 = it4 = boxCluster.getMergedBoxDataSet().iterator();

                     while (it3.hasNext()) {
                        MergedBoxData mergedBoxData = (MergedBoxData)it4.next();
                        Vec3 vec2 = mergedBoxData.getVec32();
                        Vec3 vec3 = mergedBoxData.getVec33();
                        Vec3 vec4 = mergedBoxData.getVec34();
                        Vec3 vec5 = mergedBoxData.getVec3();
                        it3 = it4;
                        renderer.drawQuad(vec2, vec3, vec5, vec4, n2);
                     }

                     if ((Boolean)this.lines.getValue()) {
                        Iterator it5;
                        it3 = it5 = boxCluster.getMergedBoxFaceList().iterator();

                        while (it3.hasNext()) {
                           MergedBoxFace mergedBoxFace = (MergedBoxFace)it5.next();
                           Vec3 vec6 = mergedBoxFace.getVec();
                           Vec3 vec7 = mergedBoxFace.getVec2();
                           it3 = it5;
                           renderer.drawLine(vec6, vec7, value, color2);
                        }
                     }
                     continue label60;
                  }

                  it3 = it2;
               }
            }

            renderer.end();
            return;
         }
      }
   }

   @Override
   public void onDisable() {
      this.blockPosList.clear();
      this.spawnableBlocks.clear();
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      IEspTarget espTarget = null;
      IEspTarget espTarget2 = null;
      ESP esp = null;
      IRenderer3D renderer = event.getRenderer();
      float partialTicks = event.getPartialTicks();
      PoseStack pose = event.getMatrixStack();
      String str = "";
      Camera camera;
      Vec3 vec = (camera = Globals.mc.gameRenderer.getMainCamera()).position();
      Frustum frustum = new Frustum(new Matrix4f().rotation(camera.rotation().conjugate(new Quaternionf())), getProjectionMatrix(partialTicks));
      frustum.prepare(vec.x, vec.y, vec.z);
      boolean flag = (Boolean)this.entities.getValue();
      boolean flag2 = (Boolean)this.storages.getValue();
      boolean flag3 = this.mode.getValue() == ESPMode.SHADER;

      boolean flag4 = flag3;
      if (this.mode2.getValue() == ESPMode.SHADER) {
         flag3 = true;
      } else {
         flag3 = false;
      }

      boolean flag5 = flag3;
      if (flag) {
         Iterator it = WorldUtils.getEntities().iterator();

         while (it.hasNext()) {
            Entity entity = (Entity)it.next();
            if (!this.shouldRenderEntity(entity)) {
            } else {
               AABB box = entity.getBoundingBox();
               if (!frustum.isVisible(box)) {
               } else {
                  this.iEspTargetList.add(new EspEntityTarget(this, entity));
               }
            }
         }
      }

      if (flag2) {
         Iterator it2 = WorldUtils.getBlockEntities(false).iterator();

         while (it2.hasNext()) {
            BlockEntity blockEntity = (BlockEntity)it2.next();
            if (!this.shouldRenderBlockEntity(blockEntity)) {
            } else {
               VoxelShape shape;
               if ((shape = blockEntity.getBlockState().getShape(Globals.mc.level, blockEntity.getBlockPos())).isEmpty()) {
               } else {
                  AABB box2 = shape.bounds().move(blockEntity.getBlockPos());
                  if (!frustum.isVisible(box2)) {
                  } else {
                     this.iEspTargetList.add(new EspBlockEntityTarget(this, blockEntity));
                  }
               }
            }
         }
      }

      label267: {
         this.iEspTargetList
            .sort(
               (a, b) -> {
                  IEspTarget espTarget3 = a;
                  AABB box3 = espTarget3.getBox();
                  return Double.compare(
                     b.getBox().distanceToSqr(Globals.mc.getCameraEntity().position()), box3.distanceToSqr(Globals.mc.getCameraEntity().position())
                  );
               }
            );
         if (!this.iEspTargetList.isEmpty() && (flag4 || flag5)) {
            this.chamsShaderManager
               .updateUniforms(
                  (Boolean)this.fill.getValue(),
                  this.opacity2.getValue().intValue() / 255.0F,
                  this.filling.getValue().ordinal(),
                  (Boolean)this.outline2.getValue(),
                  this.width2.getValue(),
                  (Boolean)this.fade.getValue(),
                  (Boolean)this.rainbowGradient.getValue(),
                  ColorsModule.INSTANCE.saturation.getValue().intValue() / 100.0F,
                  (float)(System.currentTimeMillis() - RusherHackClient.START_TIME) / 1000.0F
               );
            CameraRenderState cameraRenderState = Globals.mc.gameRenderer.getLevelRenderState().cameraRenderState;
            PoseStack poseStack = new PoseStack();
            Iterator it3 = this.iEspTargetList.iterator();

            label259:
            while (true) {
               flag3 = it3.hasNext();

               EspBlockEntityTarget espBlockEntityTarget;
               do {
                  if (!flag3) {
                     break label259;
                  }

                  IEspTarget espTarget4;
                  flag3 = (espTarget4 = (IEspTarget)it3.next()) instanceof EspEntityTarget;
                  if (str == null) {
                     break label267;
                  }

                  label288: {
                     label221:
                     if (str != null) {
                        if (flag3) {
                           EspEntityTarget espEntityTarget = (EspEntityTarget)espTarget4;
                           flag3 = flag4;
                           if (str == null) {
                              break label221;
                           }

                           if (flag4) {
                              Entity entity2 = espEntityTarget.getEntity();
                              Color color2 = ColorsModule.INSTANCE.getEntityColor(entity2, this.colorMode2.getValue());
                              EntityRenderState entityRenderState = Globals.mc.getEntityRenderDispatcher().extractEntity(entity2, partialTicks);
                              this.chamsShaderManager.setColor(color2.getRGB());
                              Globals.mc
                                 .getEntityRenderDispatcher()
                                 .submit(entityRenderState, cameraRenderState, entityRenderState.x - vec.x, entityRenderState.y - vec.y, entityRenderState.z - vec.z, poseStack, this.chamsShaderManager.getSubmitNodeStorage());
                              if (str != null) {
                                 continue label259;
                              }
                           }
                        }

                        espTarget = espTarget4;
                        if (str == null) {
                           break label288;
                        }

                        flag3 = espTarget4 instanceof EspBlockEntityTarget;
                     }

                     if (!flag3) {
                        continue label259;
                     }

                     espTarget = espTarget4;
                  }

                  espBlockEntityTarget = (EspBlockEntityTarget)espTarget;
                  flag3 = flag5;
               } while (str == null);

               if (flag5) {
                  BlockEntity blockEntity2 = espBlockEntityTarget.getBlockEntity();
                  BlockEntityRenderState blockEntityRenderState = Globals.mc.getBlockEntityRenderDispatcher().tryExtractRenderState(blockEntity2, partialTicks, null);
                  BlockPos pos = blockEntity2.getBlockPos();
                  Color color3 = ColorsModule.INSTANCE.getBlockEntityColor(blockEntity2, this.colorMode.getValue());
                  this.chamsShaderManager.setColor(color3.getRGB());
                  poseStack.pushPose();
                  poseStack.translate(pos.getX() - vec.x, pos.getY() - vec.y, pos.getZ() - vec.z);

                  try {
                     label255: {
                        label254: {
                           if (str != null) {
                              label250:
                              if (blockEntityRenderState != null) {
                                 flag3 = blockEntity2 instanceof BeaconBlockEntity;
                                 if (str != null) {
                                    if (flag3) {
                                       break label250;
                                    }

                                    flag3 = blockEntity2 instanceof SpawnerBlockEntity;
                                 }

                                 if (str != null) {
                                    if (flag3) {
                                       break label250;
                                    }

                                    flag3 = blockEntity2 instanceof BrushableBlockEntity;
                                 }

                                 if (str != null) {
                                    if (flag3) {
                                       break label250;
                                    }

                                    flag3 = blockEntity2 instanceof StructureBlockEntity;
                                 }

                                 if (!flag3) {
                                    break label254;
                                 }
                              }

                              Globals.mc.getBlockRenderer().renderSingleBlock(blockEntity2.getBlockState(), poseStack, this.chamsShaderManager.getOutlineBufferSource(), 0, 0);
                           }

                           if (str != null) {
                              break label255;
                           }
                        }

                        Globals.mc.getBlockEntityRenderDispatcher().submit(blockEntityRenderState, poseStack, this.chamsShaderManager.getSubmitNodeStorage(), cameraRenderState);
                     }
                  } catch (Throwable e) {
                  }

                  poseStack.popPose();
                  if (str == null) {
                     break;
                  }
               }
            }

            this.chamsShaderManager.renderOutline();
         }

         renderer.begin(pose);
         flag3 = (Boolean)this.light.getValue();
      }

      label198:
      if (str != null) {
         if (flag3) {
            ObjectIterator it4;
            ObjectIterator it5 = it4 = this.spawnableBlocks.object2BooleanEntrySet().iterator();

            while (it5.hasNext()) {
               Entry entry;
               Vec3 vec2 = (Vec3)(entry = (Entry)it4.next()).getKey();
               flag3 = entry.getBooleanValue();
               if (str == null) {
                  break label198;
               }

               int n = ColorUtils.transparency(flag3 ? Color.RED : Color.YELLOW, 64).getRGB();
               it5 = it4;
               renderer.drawPlane(vec2.x, vec2.y, vec2.z, 1.0, 1.0, Direction.UP, true, false, n);
            }
         }

         flag3 = flag;
      }

      if (str != null) {
         if (flag3 && this.mode.getValue() == ESPMode.BOX) {
            flag3 = true;
         } else {
            flag3 = false;
         }
      }

      boolean flag6 = flag3;
      flag3 = flag2;
      if (str != null) {
         if (flag2 && this.mode2.getValue() == ESPMode.BOX) {
            flag3 = true;
         } else {
            flag3 = false;
         }
      }

      label292: {
         label293: {
            label294: {
               boolean flag7 = flag3;
               if (str != null) {
                  if (!flag6) {
                     flag3 = flag7;
                     if (str == null) {
                        break label293;
                     }

                     if (!flag7) {
                        break label294;
                     }
                  }

                  renderer.setLineWidth(this.width.getValue());
               }

               Iterator it6 = this.iEspTargetList.iterator();

               label163:
               while (true) {
                  flag3 = it6.hasNext();

                  int n2;
                  EspBlockEntityTarget espBlockEntityTarget2;
                  do {
                     if (!flag3) {
                        break label163;
                     }

                     IEspTarget espTarget5;
                     n2 = ColorUtils.transparency((espTarget5 = (IEspTarget)it6.next()).getColor(), this.opacity3.getValue());
                     flag3 = espTarget5 instanceof EspEntityTarget;
                     if (str == null) {
                        break label293;
                     }

                     label296: {
                        label155:
                        if (str != null) {
                           if (flag3) {
                              EspEntityTarget espEntityTarget2 = (EspEntityTarget)espTarget5;
                              flag3 = flag6;
                              if (str == null) {
                                 break label155;
                              }

                              if (flag6) {
                                 AABB box4 = espEntityTarget2.getBox();
                                 renderer.drawBox(
                                    box4.minX,
                                    box4.minY,
                                    box4.minZ,
                                    box4.maxX - box4.minX,
                                    box4.maxY - box4.minY,
                                    box4.maxZ - box4.minZ,
                                    (Boolean)this.fill2.getValue(),
                                    (Boolean)this.outline.getValue(),
                                    n2
                                 );
                                 if (str != null) {
                                    continue label163;
                                 }
                              }
                           }

                           espTarget2 = espTarget5;
                           if (str == null) {
                              break label296;
                           }

                           flag3 = espTarget5 instanceof EspBlockEntityTarget;
                        }

                        if (!flag3) {
                           continue label163;
                        }

                        espTarget2 = espTarget5;
                     }

                     espBlockEntityTarget2 = (EspBlockEntityTarget)espTarget2;
                     flag3 = flag7;
                  } while (str == null);

                  if (flag7) {
                     AABB box5 = espBlockEntityTarget2.getBox();
                     renderer.drawBox(
                        box5.minX,
                        box5.minY,
                        box5.minZ,
                        box5.maxX - box5.minX,
                        box5.maxY - box5.minY,
                        box5.maxZ - box5.minZ,
                        (Boolean)this.fill2.getValue(),
                        (Boolean)this.outline.getValue(),
                        n2
                     );
                     if (str == null) {
                        break;
                     }
                  }
               }
            }

            renderer.end();
            esp = this;
            if (str == null) {
               break label292;
            }

            flag3 = (Boolean)this.tunnels.getValue();
         }

         if (!flag3) {
            return;
         }

         esp = this;
      }

      esp.renderTunnels(event.getRenderer(), pose, frustum, vec, partialTicks);
   }

   private float[] projectBoundingBox(AABB box, int n, int n2) {
      float f = -1.0F;
      float f2 = -1.0F;
      float f3 = n + 1;
      float f4 = n2 + 1;
      Vec3[] vec3s = new Vec3[]{new Vec3(box.minX, box.minY, box.minZ), null, null, null, null, null, null, null};
      vec3s[1] = new Vec3(box.maxX, box.maxY, box.maxZ);
      vec3s[2] = new Vec3(box.minX, box.maxY, box.maxZ);
      vec3s[3] = new Vec3(box.minX, box.minY, box.maxZ);
      vec3s[4] = new Vec3(box.maxX, box.minY, box.maxZ);
      vec3s[5] = new Vec3(box.maxX, box.minY, box.minZ);
      vec3s[6] = new Vec3(box.maxX, box.maxY, box.minZ);
      vec3s[7] = new Vec3(box.minX, box.maxY, box.minZ);
      int n3 = vec3s.length;

      for (int i = 0; i < n3; i++) {
         Vec3 vec = vec3s[i];
         Vec2 vec2;
         if ((vec2 = Renderer3DImpl.renderer3DImpl.projectToScreen(vec)) != null) {
            f = Math.max(f, vec2.x);
            f2 = Math.max(f2, vec2.y);
            f3 = Math.min(f3, vec2.x);
            f4 = Math.min(f4, vec2.y);
         }
      }

      if (f != -1.0F && f2 != -1.0F) {
         if (f3 != n + 1) {
            if (f4 != n2 + 1) {
               float[] floats = new float[]{f, 0.0F, 0.0F, 0.0F};
               floats[1] = f2;
               floats[2] = f3;
               floats[3] = f4;
               return floats;
            }
         }
      }

      return null;
   }

   public ESP() {
      super("ESP", "Highlight entities in the world", ModuleCategory.RENDER);
      NumberSetting setting = new NumberSetting<>("Range", 500.0, 0.0, 500.0);
      this.numberSetting = setting.setHidden(true);
      EspTargetGroup espTargetGroup = new EspTargetGroup(this);
      CollapsibleSettingGroup collapsibleSettingGroup2 = espTargetGroup.withDefaults(false, true);
      this.collapsibleSettingGroup = collapsibleSettingGroup2.withEndCrystals(true);
      NumberSetting setting2 = new NumberSetting<>("Range", 500.0, 0.0, 500.0);
      this.numberSetting2 = setting2.setHidden(true);
      this.tunnels = new BooleanSetting("Tunnels", false).onChange(a -> {
         if (a && Globals.mc.level != null && this.isToggled()) {
            RusherHackClient.rusherHackClient.getChunkProcessorImpl().reloadChunks();
         }
      });
      this.vertical = new BooleanSetting("Vertical", "Detect vertical tunnels", false).onChange(a2 -> {
         if (a2 && Globals.mc.level != null && this.isToggled() && (Boolean)this.tunnels.getValue()) {
            RusherHackClient.rusherHackClient.getChunkProcessorImpl().reloadChunks();
         }
      });
      this.strictness = new NumberSetting<>("Strictness", 5, 2, 10).onChange(a3 -> {
         if (Globals.mc.level != null && this.isToggled()) {
            RusherHackClient.rusherHackClient.getChunkProcessorImpl().reloadChunks();
         }
      });
      Integer n = 50;
      this.opacity3 = new NumberSetting<>("Opacity", n, 1, 255);
      Integer n2 = 1;
      this.width2 = new NumberSetting<>("Width", n2, 1, 10);
      this.spawnableBlocks = new Object2BooleanOpenHashMap();
      this.iEspTargetList = new ArrayList<>();
      this.blockPosList = new CopyOnWriteArrayList<>();
      this.tunnelNeedsRefresh = true;
      this.chunkPosMap = new HashMap<>();
      this.chamsShaderManager = new ChamsShaderManager(false);
      INSTANCE = this;
      this.entities.addSubSettings(this.mode, this.colorMode2, this.numberSetting, this.collapsibleSettingGroup);
      this.collapsibleSettingGroup.addSubSettings(new Setting[]{this.itemFrames});
      this.targets.addSubSettings(this.chests, this.enderChests, this.shulkerBoxes, this.barrels, this.dispensers, this.furnaces, this.hoppers, this.others);
      this.storages.addSubSettings(this.mode2, this.colorMode, this.numberSetting2, this.targets);
      this.light.addSubSettings(this.level, this.throughWalls);
      this.vertical.addSubSettings(new Setting[]{this.minHeight});
      this.tunnels.addSubSettings(this.strictness, this.vertical, this.render, this.opacity, this.lines, this.lineWidth, this.color);
      this.fill2.addSubSettings(new Setting[]{this.opacity3});
      this.outline.addSubSettings(new Setting[]{this.width});
      this.boxSettings.addSubSettings(this.fill2, this.outline);
      this.cSGOSettings.addSubSettings(this.thickness, this.outline3, this.square);
      this.imageSettings.addSubSettings(new Setting[]{this.scale2});
      this.fill.addSubSettings(this.filling, this.opacity2);
      this.outline2.addSubSettings(this.width2, this.fade);
      this.shaderSettings.addSubSettings(this.rainbowGradient, this.fill, this.outline2);
      this.itemNames.addSubSettings(this.customFont, this.scale);
      this.registerSettings(this.entities, this.storages, this.itemNames, this.light, this.tunnels, this.shaderSettings, this.boxSettings, this.cSGOSettings, this.imageSettings);

      try {
         this.textureGraphic = new TextureGraphic("rusherhack/graphics/scarlet.png", 256, 256);
      } catch (Throwable e) {
         ILogger logger = this.getLogger();
         logger.warn("Failed to load image graphic", new Object[]{e});
      }

      RusherHackClient.rusherHackClient.getChunkProcessorImpl().registerProcessee(new EspChunkProcessor());
   }
}
