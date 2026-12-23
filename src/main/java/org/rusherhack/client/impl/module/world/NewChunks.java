package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.impl.util.NewChunksProcessor;
import org.rusherhack.client.impl.util.enums.NewChunksMode;
import org.rusherhack.client.impl.command.NewChunksCommand;

import net.minecraft.world.level.biome.Biome;

import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.awt.Color;
import java.io.File;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.HashMapPalette;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LinearPalette;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.chunk.SingleValuePalette;
import net.minecraft.world.level.chunk.PalettedContainer.Data;
import org.rusherhack.client.ChunkProcessorImpl;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.world.IMixinPalettedContainer;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.events.world.EventChunk$Load;
import org.rusherhack.client.api.feature.command.ModuleCommand;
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
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.IOUtils;

public final class NewChunks extends ToggleableModule {
   private static final File file = new File(RusherHackAPI.getConfigPath().toFile(), "newchunks");
   private static final File file2 = new File(NewChunks.file, "logs");
   private final BooleanSetting inverse = new BooleanSetting("Inverse", false);
   private final ColorSetting nether = new ColorSetting("Nether", ColorUtils.transparency(Color.RED, 64));
   public final HashSet<ChunkPos> chunkPosSet;
   private boolean pendingSound;
   private final EnumSetting<NewChunksYLevel> yLevel = new EnumSetting<>("YLevel", NewChunksYLevel.VOID);
   private final HashSet<ChunkPos> chunkPosSet2;
   private final NullSetting renderSettings = new NullSetting("Render Settings");
   private final BooleanSetting fill = new BooleanSetting("Fill", true);
   private final BooleanSetting log = new BooleanSetting("Log", false);
   private final BooleanSetting alerts = new BooleanSetting("Alerts", "Alerts for new chunks", false);
   private final BooleanSetting fresh = new BooleanSetting("Fresh", "Ignores new sections under Y level 0", true);
   private final ColorSetting overworld = new ColorSetting("Overworld", ColorUtils.transparency(Color.GREEN, 64));
   private final BooleanSetting chat = new BooleanSetting("Chat", false);
   private final NumberSetting<Integer> customYLevel = new NumberSetting<>("CustomYLevel", 0, -64, 320).setVisibility(() -> this.yLevel.getValue().equals(NewChunksYLevel.CUSTOM));
   private final NullSetting colors = new NullSetting("Colors");
   private final IntSet intSet;
   public final EnumSetting<NewChunksMode> mode = new EnumSetting<>("Mode", NewChunksMode.PALETTE);
   public static NewChunks INSTANCE;
   public final HashMap<ResourceKey<Level>, HashSet<ChunkPos>> newChunksByDimension;
   private final BooleanSetting chunkPos = new BooleanSetting("ChunkPos", false);
   private final BooleanSetting outline = new BooleanSetting("Outline", true);
   private final ColorSetting end = new ColorSetting("End", ColorUtils.transparency(Color.GRAY, 64));
   private final BooleanSetting sound = new BooleanSetting("Sound", true);
   private final NumberSetting<Float> width = new NumberSetting<>("Width", 2.0F, 1.0F, 5.0F);

   @Subscribe
   private void onQuit(EventQuit event) {
      this.newChunksByDimension.clear();
      this.chunkPosSet.clear();
   }

   public ModuleCommand buildCommand() {
      return new NewChunksCommand(this, this);
   }

   @Override
   public void onEnable() {
      if (Globals.mc.player == null) {
         this.newChunksByDimension.clear();
      }

      this.chunkPosSet.clear();
      this.chunkPosSet2.clear();
   }

   public void markNewChunk(ChunkPos chunkPos2) {
      long l = 48129782305469L;
      this.newChunksByDimension.putIfAbsent(Globals.mc.level.dimension(), new HashSet<>());
      this.newChunksByDimension.get(Globals.mc.level.dimension()).add(chunkPos2);
      if ((Boolean)this.alerts.getValue()) {
         if ((Boolean)this.sound.getValue()) {
            this.pendingSound = true;
         }

         String str = this.chunkPos.getValue() ? chunkPos2.x + ", " + chunkPos2.z : chunkPos2.x * 16 + ", " + chunkPos2.z * 16;
         String str2 = "New chunk found at " + str;
         if ((Boolean)this.chat.getValue()) {
            ChatUtils.print(str2);
         }

         if ((Boolean)this.log.getValue()) {
            File file3 = new File(file2, ServerState.serverState.getServerIP() + ".txt");
            long l2 = 1551742632936537886L ^ l;
            Object[] args = new Object[]{ServerState.serverState.getServerIP(), null, null};
            args[1] = IOUtils.LOG_DATE_FORMAT.format(Date.from(Instant.now()));
            args[2] = str2;
            String str3 = String.format("[%s][%s] %s", args);

            try {
               IOUtils.writeStringToFile(file3, str3, true, false);
               return;
            } catch (Throwable e) {
               ILogger logger = this.getLogger();
               logger.error("Failed to write to log file", new Object[]{e});
            }
         }
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.pendingSound && Globals.mc.player.tickCount % 20 == 0) {
         Globals.mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
         this.pendingSound = false;
      }

      this.newChunksByDimension.putIfAbsent(Globals.mc.level.dimension(), new HashSet<>());
      this.chunkPosSet.clear();
      if ((Boolean)this.inverse.getValue()) {
         Iterator it = WorldUtils.getChunks().iterator();

         while (it.hasNext()) {
            ChunkPos chunkPos2 = ((LevelChunk)it.next()).getPos();
            if (!this.newChunksByDimension.get(Globals.mc.level.dimension()).contains(chunkPos2)) {
               this.chunkPosSet.add(chunkPos2);
            }
         }
      } else {
         ChunkPos chunkPos3 = Globals.mc.player.chunkPosition();

         int n;
         int n2;
         int n3;
         for (n2 = -(n3 = Globals.mc.options.renderDistance().get()); n2 < n3; n2++) {
            for (n = -n3; n < n3; ) {
               this.chunkPosSet.add(new ChunkPos(chunkPos3.x + n2, chunkPos3.z + n++));
            }
         }

         this.chunkPosSet.removeIf(a -> {
            if (!this.newChunksByDimension.get(Globals.mc.level.dimension()).contains(a)) {
               return true;
            } else {
               return false;
            }
         });
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      if (this.mode.getValue().equals(NewChunksMode.LIQUID_MOTION)) {
         Packet packet;
         if ((packet = receive.getPacket()) instanceof ClientboundBlockUpdatePacket) {
            ClientboundBlockUpdatePacket packet2 = (ClientboundBlockUpdatePacket)packet;
            this.checkLiquidFlow(packet2.getPos(), packet2.getBlockState());
         } else {
            Packet packet3;
            if ((packet3 = receive.getPacket()) instanceof ClientboundSectionBlocksUpdatePacket) {
               ((ClientboundSectionBlocksUpdatePacket)packet3).runUpdates(this::checkLiquidFlow);
            }
         }
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      NewChunks newChunks = this;
      if (!newChunks.chunkPosSet.isEmpty()) {
         Dimension dimension = Dimension.getLoaded();
         IRenderer3D renderer = event.getRenderer();
         renderer.begin(event.getMatrixStack());
         renderer.setLineWidth(newChunks.width.getValue());
         double d = EntityUtils.interpolateEntityPosition(Globals.mc.player, event.getPartialTicks())[1];
         double d2 = switch ((NewChunksYLevel)newChunks.yLevel.getValue()) {
            case VOID -> Math.max(WorldUtils.getMinY(), Globals.mc.player.getY() - 256.0);
            case SKY -> d + 20.0;
            case PLAYER -> d;
            case CUSTOM -> newChunks.customYLevel.getValue().intValue();
         };
         ColorSetting colorSetting;
         NewChunks newChunks2;
         if (dimension.equals(Dimension.NETHER)) {
            newChunks2 = newChunks;
            colorSetting = newChunks.nether;
         } else if (dimension.equals(Dimension.END)) {
            colorSetting = newChunks.end;
            newChunks2 = newChunks;
         } else {
            colorSetting = newChunks.overworld;
            newChunks2 = newChunks;
         }

         for (Iterator it = newChunks2.chunkPosSet.iterator(); it.hasNext(); ) {
            ChunkPos chunkPos2 = (ChunkPos)it.next();
            renderer.drawPlane(
               chunkPos2.getMinBlockX(),
               d2,
               chunkPos2.getMinBlockZ(),
               16.0,
               16.0,
               Direction.DOWN,
               (Boolean)newChunks.fill.getValue(),
               (Boolean)newChunks.outline.getValue(),
               colorSetting.getValueRGB()
            );
         }

         Iterator it2 = newChunks.chunkPosSet2.iterator();

         while (it2.hasNext()) {
            ChunkPos chunkPos3 = (ChunkPos)it2.next();
            double d3 = chunkPos3.getMinBlockX();
            double d4 = chunkPos3.getMinBlockZ();
            renderer.drawPlane(d3, d2, d4, 16.0, 16.0, Direction.DOWN, false, true, Color.BLUE.getRGB());
         }

         renderer.end();
      }
   }

   private void checkLiquidFlow(BlockPos pos, BlockState state) {
      if (!(Boolean)this.fresh.getValue() || pos.getY() >= 0) {
         ChunkPos chunkPos2 = new ChunkPos(pos);
         if (!this.newChunksByDimension.get(Globals.mc.level.dimension()).contains(chunkPos2)) {
            if (!state.getFluidState().isEmpty() && !state.getFluidState().isSource()) {
               Direction[] directions;
               int n = (directions = Direction.values()).length;

               for (int i = 0; i < n; i++) {
                  Direction dir;
                  if ((dir = directions[i]) != Direction.DOWN && Globals.mc.level.getBlockState(pos.relative(dir)).getFluidState().isSource()) {
                     this.markNewChunk(chunkPos2);
                  }
               }
            }
         }
      }
   }

   private boolean hasLegacyBiomes(LevelChunkSection levelChunkSection, boolean flag) {
      PalettedContainerRO palettedContainerRO;
      if (!((palettedContainerRO = levelChunkSection.getBiomes()) instanceof PalettedContainer)) {
         return false;
      }

      Palette<Holder<Biome>> palette;
      IMixinPalettedContainer palettedContainer;
      if ((palette = (Palette<Holder<Biome>>)(palettedContainer = (IMixinPalettedContainer)palettedContainerRO).getData().palette()) instanceof SingleValuePalette) {
         return false;
      }

      boolean flag2;
      if ((flag2 = palette.maybeHas(a -> a.is(Biomes.PLAINS))) && flag) {
         this.intSet.clear();
         palettedContainer.getData().storage().getAll(this.intSet::add);
         IntIterator it = this.intSet.iterator();

         while (it.hasNext()) {
            int n = (Integer)it.next();
            if (((Holder)palette.valueFor(n)).is(Biomes.PLAINS)) {
               return false;
            }
         }
      }

      return flag2;
   }

   @Subscribe(stage = Stage.ON)
   private void onChunkLoad(EventChunk$Load load) {
      ResourceKey key = load.getChunk().getLevel().dimension();
      this.newChunksByDimension.putIfAbsent(key, new HashSet<>());
      if (this.mode.getValue().equals(NewChunksMode.PALETTE)) {
         ChunkPos chunkPos2 = load.getChunkPos();
         LevelChunk levelChunk = load.getChunk();
         if (!this.newChunksByDimension.get(key).contains(chunkPos2)) {
            LevelChunkSection[] levelChunkSections;
            if ((levelChunkSections = levelChunk.getSections()).length != 0) {
               LevelChunkSection levelChunkSection = levelChunkSections[0];
               if (!Dimension.getLoaded().equals(Dimension.END) && !Dimension.getLoaded().equals(Dimension.NETHER)) {
                  if (this.hasLegacyBiomes(levelChunkSection, true)) {
                     this.markNewChunk(chunkPos2);
                  } else {
                     if ((Boolean)this.fresh.getValue()) {
                        int n = levelChunk.getSectionIndex(0);
                        AtomicBoolean atomicBoolean = new AtomicBoolean(false);

                        for (int i = n; i < levelChunkSections.length; ) {
                           LevelChunkSection levelChunkSection2;
                           LevelChunkSection levelChunkSection3 = levelChunkSection2 = levelChunkSections[i];
                           Predicate<net.minecraft.world.level.block.state.BlockState> predicate = a -> a.getBlock().equals(Blocks.COPPER_ORE);
                           i++;
                           ChunkProcessorImpl.scanSection(levelChunkSection3, predicate, (a2, b) -> {
                              atomicBoolean.set(true);
                           });
                        }

                        if (!atomicBoolean.get()) {
                           return;
                        }
                     }

                     Palette palette;
                     if ((palette = ((IMixinPalettedContainer)levelChunkSection.getStates()).getData().palette()).getSize() != 0) {
                        if (palette instanceof LinearPalette && ((BlockState)palette.valueFor(0)).getBlock().equals(Blocks.AIR)) {
                           this.markNewChunk(chunkPos2);
                        } else {
                           if (palette instanceof HashMapPalette) {
                              LevelChunkSection[] levelChunkSections2 = levelChunkSections;
                              int n2 = levelChunkSections.length;

                              for (int j = 0; j < n2; j++) {
                                 Palette palette2;
                                 Data data;
                                 if ((palette2 = (data = ((IMixinPalettedContainer)levelChunkSections2[j].getStates()).getData()).palette()) instanceof LinearPalette
                                    || palette2 instanceof HashMapPalette) {
                                    this.intSet.clear();
                                    data.storage().getAll(this.intSet::add);
                                    if (palette2.getSize() > this.intSet.size()) {
                                       this.markNewChunk(chunkPos2);
                                       return;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               } else {
                  if (this.hasLegacyBiomes(levelChunkSection, false)) {
                     this.markNewChunk(chunkPos2);
                  }
               }
            }
         }
      }
   }

   public NewChunks() {
      super("NewChunks", "Highlights new chunks", ModuleCategory.WORLD);
      this.newChunksByDimension = new HashMap<>();
      this.chunkPosSet = new HashSet<>();
      this.chunkPosSet2 = new HashSet<>();
      this.pendingSound = false;
      this.intSet = new IntOpenHashSet();
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "chunks", () -> {
         if (Globals.mc.level == null) {
            return null;
         } else {
            return !this.newChunksByDimension.containsKey(Globals.mc.level.dimension()) ? null : this.newChunksByDimension.get(Globals.mc.level.dimension());
         }
      });
      file2.mkdirs();
      this.alerts.addSubSettings(this.sound, this.chat, this.log, this.chunkPos);
      this.renderSettings.addSubSettings(this.colors, this.yLevel, this.customYLevel, this.fill, this.outline);
      this.colors.addSubSettings(this.overworld, this.nether, this.end);
      this.outline.addSubSettings(new Setting[]{this.width});
      this.registerSettings(this.mode, this.inverse, this.alerts, this.fresh, this.renderSettings);
      RusherHackClient.rusherHackClient.getChunkProcessorImpl().registerProcessee(new NewChunksProcessor());
   }

   @Override
   public org.rusherhack.client.api.feature.command.ModuleCommand createCommand() { return this.buildCommand(); }
}
