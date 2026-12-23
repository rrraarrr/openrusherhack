package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.config.SearchBlockEntryConfig;
import org.rusherhack.client.impl.config.SearchBlockListConfig;
import org.rusherhack.client.impl.config.SearchEntityListConfig;
import org.rusherhack.client.impl.setting.SearchBlockListSetting;
import org.rusherhack.client.impl.setting.SearchEntityListSetting;
import org.rusherhack.client.impl.setting.SearchItemListSetting;
import org.rusherhack.client.impl.util.SearchBlockEntry;
import org.rusherhack.client.impl.util.SearchChunkCache;
import org.rusherhack.client.impl.util.SearchChunkProcessor;
import org.rusherhack.client.impl.util.SearchEntityEntry;
import org.rusherhack.client.impl.util.SearchItemEntry;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.world.IMixinBaseSpawner;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.events.world.EventEntity$Add;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.EntityUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.Timer;
import org.rusherhack.core.utils.TriConsumer;

public final class Search extends ToggleableModule {
   private final BooleanSetting sound = new BooleanSetting("Sound", false);
   public final BooleanSetting booleanSetting;
   private final BooleanSetting sound2 = new BooleanSetting("Sound", false);
   private final BooleanSetting tracer = new BooleanSetting("Tracer", true);
   private final NumberSetting<Double> range = new NumberSetting<>("Range", 0.0, 0.0, 500.0).incremental(1.0);
   final SearchEntityListSetting searchEntityListSetting;
   public static Search INSTANCE;
   private final BooleanSetting box = new BooleanSetting("Box", true);
   private final BooleanSetting ignoreNaturalChests = new BooleanSetting("IgnoreNaturalChests", false);
   private final BooleanSetting ignoreSingleChests = new BooleanSetting("IgnoreSingleChests", false);
   private final BooleanSetting fill = new BooleanSetting("Fill", true);
   public final SearchChunkProcessor searchChunkProcessor;
   private final NumberSetting<Double> range2 = new NumberSetting<>("Range", 0.0, 0.0, 500.0).incremental(1.0);
   private final BooleanSetting alert = new BooleanSetting("Alert", false);
   public final BooleanSetting illegalBedrock = new BooleanSetting("IllegalBedrock", false);
   public final ConcurrentHashMap<ChunkPos, SearchChunkCache> chunkPosMap;
   public final BooleanSetting alert2 = new BooleanSetting("Alert", false);
   private final BooleanSetting outline = new BooleanSetting("Outline", false);
   private final NullSetting renderSettings = new NullSetting("Render Settings");
   public boolean pendingSound;
   private final BooleanSetting alert3 = new BooleanSetting("Alert", false);
   private final Timer timer = new Timer();
   public final ColorSetting colorSetting;
   final SearchItemListSetting searchItemListSetting;
   public final SearchBlockListSetting searchBlockListSetting = new SearchBlockListSetting(this, "Blocks", "Modify Search Blocks");
   private final EnumSetting<SearchColorMode> colorMode = new EnumSetting<>("ColorMode", SearchColorMode.DYNAMIC);
   public final BooleanSetting sound3 = new BooleanSetting("Sound", false);
   private final NumberSetting<Double> range3 = new NumberSetting<>("Range", 0.0, 0.0, 500.0).incremental(1.0);
   private final NumberSetting<Float> width = new NumberSetting<>("Width", 2.0F, 1.0F, 5.0F).incremental(0.5);
   public final BooleanSetting activatedSpawners = new BooleanSetting("ActivatedSpawners", false);
   private static final long j = 30L;

   private void forEachBlock(TriConsumer<BlockPos, VoxelShape, Integer> triConsumer) {
      Iterator it = this.chunkPosMap.values().iterator();

      while (it.hasNext()) {
         SearchChunkCache searchChunkCache;
         Iterator it2 = (searchChunkCache = (SearchChunkCache)it.next()).blocks.keySet().iterator();

         while (it2.hasNext()) {
            BlockPos pos = (BlockPos)it2.next();
            if (this.range3.getValue() > 0.0 && pos.getCenter().distanceTo(Globals.mc.player.position()) > this.range3.getValue()) {
            } else {
               Tuple tuple = searchChunkCache.blocks.get(pos);
               triConsumer.accept(pos, (VoxelShape)tuple.getA(), this.colorMode.getValue().getColor((Integer)tuple.getB()));
            }
         }
      }
   }

   public Search() {
      super("Search", "Search for specific blocks and entities", ModuleCategory.RENDER);
      this.searchEntityListSetting = new SearchEntityListSetting(this, "Entities", "Modify Search Entities");
      this.searchItemListSetting = new SearchItemListSetting(this, "Items", "Modify Search Items");
      ColorSetting colorSetting2 = new ColorSetting("Color", ColorUtils.transparency(Color.CYAN, 50));
      this.colorSetting = colorSetting2.setThemeSync(true);
      BooleanSetting setting = new BooleanSetting("Debug", false);
      this.booleanSetting = setting.setHidden(true);
      this.searchChunkProcessor = new SearchChunkProcessor();
      this.chunkPosMap = new ConcurrentHashMap<>();
      this.pendingSound = false;
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "blocks", () -> {
         Search search = this;
         ArrayList list = new ArrayList();
         search.forEachBlock((a, b, c) -> {
            BlockPos pos = a;
            List list2 = list;
            list2.add(pos);
         });
         return list;
      });
      this.searchBlockListSetting.addSubSettings(this.range3, this.alert2, this.sound3, this.illegalBedrock, this.activatedSpawners, this.ignoreNaturalChests, this.ignoreSingleChests);
      this.searchEntityListSetting.addSubSettings(this.range, this.alert, this.sound2);
      this.searchItemListSetting.addSubSettings(this.range2, this.alert3, this.sound);
      this.outline.addSubSettings(new Setting[]{this.width});
      this.box.addSubSettings(this.fill, this.outline);
      this.renderSettings.addSubSettings(this.box, this.tracer, this.colorMode, this.colorSetting);
      this.registerSettings(this.searchBlockListSetting, this.searchEntityListSetting, this.searchItemListSetting, this.renderSettings, this.booleanSetting);
      RusherHackClient.rusherHackClient.getChunkProcessorImpl().registerProcessee(this.searchChunkProcessor);
      SearchBlockEntryConfig searchBlockEntryConfig;
      if ((searchBlockEntryConfig = new SearchBlockEntryConfig()).getFile().exists()) {
         searchBlockEntryConfig.read(searchBlockEntryConfig);
         Iterator it = searchBlockEntryConfig.getItems().iterator();

         while (it.hasNext()) {
            SearchBlockEntry searchBlockEntry = (SearchBlockEntry)it.next();
            this.searchBlockListSetting.addBlockWithColor(searchBlockEntry.block(), searchBlockEntry.count());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.searchBlockListSetting);
      }

      SearchEntityListConfig searchEntityListConfig;
      if ((searchEntityListConfig = new SearchEntityListConfig()).getFile().exists()) {
         searchEntityListConfig.read(searchEntityListConfig);
         Iterator it2 = searchEntityListConfig.getItems().iterator();

         while (it2.hasNext()) {
            SearchEntityEntry searchEntityEntry = (SearchEntityEntry)it2.next();
            this.searchEntityListSetting.addEntityTypeWithColor(searchEntityEntry.entityType(), searchEntityEntry.count());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.searchEntityListSetting);
      }

      SearchBlockListConfig searchBlockListConfig;
      if ((searchBlockListConfig = new SearchBlockListConfig()).getFile().exists()) {
         searchBlockListConfig.read(searchBlockListConfig);
         Iterator it3 = searchBlockListConfig.getItems().iterator();

         while (it3.hasNext()) {
            SearchItemEntry searchItemEntry = (SearchItemEntry)it3.next();
            this.searchItemListSetting.addItemWithColor(searchItemEntry.item(), searchItemEntry.count());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.searchItemListSetting);
      }
   }

   public boolean isTargetBlock(BlockPos pos, Block block) {
      if (!this.searchBlockListSetting.isToggled()) {
         return false;
      }

      if ((Boolean)this.illegalBedrock.getValue()
         && block.equals(Blocks.BEDROCK)
         && pos.getY() > WorldUtils.getMinY() + 4
         && (pos.getY() > 4 || pos.getY() < 0)
         && pos.getY() < (Dimension.NETHER.isLoaded() ? 123 : WorldUtils.getMaxY())
         && (!Dimension.END.isLoaded() || Math.abs(pos.getX()) > 100 && Math.abs(pos.getZ()) > 100)) {
         boolean flag;
         label82: {
            boolean flag2 = true;
            if (Dimension.END.isLoaded()) {
               Iterator it = WorldUtils.getBlockEntities(false).iterator();

               while (it.hasNext()) {
                  BlockEntity blockEntity;
                  if ((blockEntity = (BlockEntity)it.next()) instanceof TheEndGatewayBlockEntity
                     && ((TheEndGatewayBlockEntity)blockEntity).getBlockPos().getCenter().distanceTo(pos.getCenter()) < 6.0) {
                     boolean flag3;
                     flag = flag3 = false;
                     break label82;
                  }
               }
            }

            flag = flag2;
         }

         if (flag) {
            return true;
         }
      }

      BlockEntity blockEntity2;
      int n;
      SpawnerBlockEntity spawnerBlockEntity;
      if (!(Boolean)this.activatedSpawners.getValue()
         || !block.equals(Blocks.SPAWNER)
         || !((blockEntity2 = Globals.mc.level.getBlockEntity(pos)) instanceof SpawnerBlockEntity)
         || (n = ((IMixinBaseSpawner)(spawnerBlockEntity = (SpawnerBlockEntity)blockEntity2).getSpawner()).getSpawnDelay()) == 20
         || spawnerBlockEntity.getLevel().dimension().equals(Level.NETHER) && n == 0) {
         if (block instanceof ChestBlock) {
            if ((Boolean)this.ignoreNaturalChests.getValue()) {
               Iterator it2 = WorldUtils.getBlockEntities(false).iterator();

               while (it2.hasNext()) {
                  BlockEntity blockEntity3;
                  SpawnerBlockEntity spawnerBlockEntity2;
                  if ((blockEntity3 = (BlockEntity)it2.next()) instanceof SpawnerBlockEntity
                     && (spawnerBlockEntity2 = (SpawnerBlockEntity)blockEntity3).getBlockPos().getCenter().distanceTo(pos.getCenter()) < 6.0) {
                     return false;
                  }
               }
            }

            if ((Boolean)this.ignoreSingleChests.getValue() && Globals.mc.level.getBlockState(pos).getValue(ChestBlock.TYPE) == ChestType.SINGLE) {
               return false;
            }
         }

         return this.searchBlockListSetting.contains(block);
      } else {
         return true;
      }
   }

   private void forEachEntity(BiConsumer<Entity, Integer> biConsumer) {
      Iterator it = WorldUtils.getEntities().iterator();

      label69:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            Entity entity;
            if ((entity = (Entity)it.next()) == null) {
               continue label69;
            }

            if (entity instanceof LocalPlayer) {
               it2 = it;
            } else {
               EntityType entityType = entity.getType();
               boolean flag = !(this.searchEntityListSetting.isToggled() && this.searchEntityListSetting.contains(entityType));

               boolean flag2 = !(this.searchItemListSetting.isToggled() && entity instanceof ItemEntity itemEntity && this.searchItemListSetting.contains(itemEntity.getItem().getItem()));

               if (flag && flag2) {
                  it2 = it;
               } else if (!flag && this.range.getValue() > 0.0 && entity.distanceTo(Globals.mc.player) > this.range.getValue()) {
                  it2 = it;
               } else if (!flag2 && this.range2.getValue() > 0.0 && entity.distanceTo(Globals.mc.player) > this.range2.getValue()) {
                  it2 = it;
               } else {
                  biConsumer.accept(entity, !flag2 ? this.colorMode.getValue().getItemColor(((ItemEntity)entity).getItem().getItem()) : this.colorMode.getValue().getEntityColor(entity));
                  it2 = it;
               }
            }
         }

         return;
      }
   }

   @Override
   public void onEnable() {
      this.chunkPosMap.clear();
      RusherHackClient.rusherHackClient.getChunkProcessorImpl().reloadChunks();
   }

   public int getBlockColor(Block block) {
      if (block instanceof EnderChestBlock || block == Blocks.NETHER_PORTAL) {
         return new Color(8323327).getRGB();
      } else if (block == Blocks.BEACON || block == Blocks.DIAMOND_ORE || block == Blocks.DIAMOND_BLOCK) {
         return Color.CYAN.getRGB();
      } else if (block == Blocks.OBSIDIAN) {
         return 3151695;
      } else if (block == Blocks.EMERALD_ORE || block == Blocks.EMERALD_BLOCK) {
         return Color.GREEN.getRGB();
      } else if (block == Blocks.COAL_ORE || block == Blocks.COAL_BLOCK) {
         return 8485743;
      } else if (block == Blocks.GOLD_ORE || block == Blocks.GOLD_BLOCK) {
         return Color.YELLOW.getRGB();
      } else if (block == Blocks.LAPIS_ORE || block == Blocks.LAPIS_BLOCK) {
         return Color.BLUE.getRGB();
      } else if (block instanceof RedStoneOreBlock || block == Blocks.REDSTONE_BLOCK) {
         return Color.RED.getRGB();
      } else {
         return block.defaultMapColor().col > 0 ? block.defaultMapColor().col : this.colorSetting.getValueRGB();
      }
   }

   @Subscribe
   private void onEntityAdd(EventEntity$Add add) {
      Entity entity = add.getEntity();
      RusherHackAPI.schedule(() -> {
         boolean flag = this.searchEntityListSetting.isToggled() && this.searchEntityListSetting.contains(entity.getType());

         boolean flag2 = flag;
         if (this.searchItemListSetting.isToggled() && entity instanceof ItemEntity itemEntity && this.searchItemListSetting.contains(itemEntity.getItem().getItem())) {
            flag = true;
         } else {
            flag = false;
         }

         boolean flag3 = flag;
         if (flag2 || flag3) {
            if (flag2 && (Boolean)this.alert.getValue()) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag4 = flag;
            if (flag2 && (Boolean)this.sound2.getValue()) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag5 = flag;
            if (flag3 && (Boolean)this.alert3.getValue()) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag6 = flag;
            if (flag3 && (Boolean)this.sound.getValue()) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag7 = flag;
            if (flag4 || flag6) {
               String str;
               Entity entity2;
               if (flag6) {
                  str = "item ";
                  entity2 = entity;
               } else {
                  str = "entity ";
                  entity2 = entity;
               }

               String str2 = EntityUtils.getNameForEntity(entity2);
               String str3 = str;
               ChatUtils.print("Search has found " + str3 + str2);
            }

            if (flag5 || flag7) {
               this.pendingSound = true;
            }
         }
      });
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      IRenderer3D renderer = event.getRenderer();
      PoseStack pose = event.getMatrixStack();
      float partialTicks = event.getPartialTicks();
      if ((Boolean)this.box.getValue()) {
         renderer.begin(pose);
         renderer.setLineWidth(this.width.getValue());
         if (this.searchBlockListSetting.isToggled()) {
            this.forEachBlock(
               (a2, b, c) -> renderer.drawShape(
                  b, a2.getX(), a2.getY(), a2.getZ(), (Boolean)this.fill.getValue(), (Boolean)this.outline.getValue(), c
               )
            );
         }

         if (this.searchEntityListSetting.isToggled() || this.searchItemListSetting.isToggled()) {
            this.forEachEntity((a3, b2) -> renderer.drawBox(a3, partialTicks, (Boolean)this.fill.getValue(), (Boolean)this.outline.getValue(), b2));
         }

         renderer.end();
      }

      if ((Boolean)this.tracer.getValue()) {
         RenderSystem.backupProjectionMatrix();
         Tracers.applyUnbobbedProjection();
         renderer.begin(pose);
         if (this.searchBlockListSetting.isToggled()) {
            this.forEachBlock((a, b3, c2) -> {
               Integer n2 = c2;
               IRenderer3D renderer2 = renderer;
               Integer n3 = ColorUtils.transparency(n2, Tracers.INSTANCE.transparency.getValue());
               renderer2.drawLine(Tracers.getCameraLookPoint(), a.getCenter(), Tracers.INSTANCE.thickness.getValue(), n3);
            });
         }

         if (this.searchEntityListSetting.isToggled() || this.searchItemListSetting.isToggled()) {
            this.forEachEntity((a4, b4) -> {
               Entity entity = a4;
               float f = partialTicks;
               Integer n = ColorUtils.transparency(b4, Tracers.INSTANCE.transparency.getValue());
               Vec3 vec = EntityUtils.interpolateEntityVec(entity, f).add(0.0, entity.getEyeHeight() / 2.0F, 0.0);
               renderer.drawLine(Tracers.getCameraLookPoint(), vec, Tracers.INSTANCE.thickness.getValue(), n);
            });
         }

         renderer.end();
         RenderSystem.restoreProjectionMatrix();
      }
   }

   @Subscribe(stage = Stage.POST)
   private void onUpdate(EventUpdate event) {
      if (Globals.mc.level == null) {
         this.chunkPosMap.clear();
      } else {
         List list = WorldUtils.getChunks();
         this.chunkPosMap.keySet().removeIf(a -> {
            ChunkPos chunkPos = a;
            LevelChunk levelChunk;
            if (!(levelChunk = Globals.mc.level.getChunk(chunkPos.x, chunkPos.z)).isEmpty() && list.contains(levelChunk)) {
               return false;
            }

            return true;
         });
         if (this.searchBlockListSetting.isToggled() && this.timer.passed(TimeUnit.SECONDS.toMillis(j))) {
            RusherHackClient.rusherHackClient.getChunkProcessorImpl().reloadChunks();
            this.timer.reset();
         }

         if (this.pendingSound) {
            Globals.mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
            this.pendingSound = false;
         }
      }
   }

   @Override
   public void onDisable() {
      this.chunkPosMap.clear();
   }
}
