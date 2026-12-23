package org.rusherhack.client;

import io.netty.buffer.Unpooled;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.Future;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.util.BitStorage;
import net.minecraft.util.ZeroBitStorage;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.GlobalPalette;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.SingleValuePalette;
import net.minecraft.world.level.chunk.PalettedContainer.Data;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.packet.IMixinClientboundSectionBlocksUpdatePacket;
import org.rusherhack.client.api.accessors.world.IMixinPalettedContainer;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.events.world.EventChunk$Load;
import org.rusherhack.client.api.events.world.EventChunk$Unload;
import org.rusherhack.client.api.system.IChunkProcessor;
import org.rusherhack.client.api.system.IChunkProcessor$Processee;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class ChunkProcessorImpl implements Globals, IChunkProcessor {
   private final ConcurrentNavigableMap<ChunkPos, Boolean> pendingChunks;
   private final LinkedHashSet<IChunkProcessor$Processee> linkedHashSet = new LinkedHashSet<>();
   private final Future<?>[] workers;

   private static boolean[] buildGlobalPredicateTable(Predicate<BlockState> predicate) {
      Predicate predicate2 = predicate;
      boolean[] booleans = new boolean[Block.BLOCK_STATE_REGISTRY.size()];

      for (BlockState state : Block.BLOCK_STATE_REGISTRY) {
         if (predicate2.test(state)) {
            booleans[Block.BLOCK_STATE_REGISTRY.getId(state)] = true;
         }
      }

      return booleans;
   }

   public static void scanSection(LevelChunkSection levelChunkSection, Predicate<BlockState> predicate, BiConsumer<Vec3i, BlockState> biConsumer) {
      if (levelChunkSection != null) {
         Data data;
         BitStorage bitStorage;
         if ((bitStorage = (data = ((IMixinPalettedContainer)levelChunkSection.getStates()).getData()).storage()) != null && !(bitStorage instanceof ZeroBitStorage)) {
            Palette palette;
            if (!((palette = data.palette()) instanceof SingleValuePalette)) {
               boolean[] booleans;
               if ((booleans = buildPalettePredicateTable(predicate, palette)).length != 0) {
                  long[] longs = bitStorage.getRaw();
                  int size = bitStorage.getSize();
                  int n = bitStorage.getBits();
                  long l = (1L << n) - 1L;
                  int n2 = 0;
                  int n3 = 0;

                  for (int i = n2; i < longs.length && n3 < size; i = ++n2) {
                     long l2 = longs[n2];

                     for (int j = 0; j <= 64 - n && n3 < size; ) {
                        int n4 = (int)(l2 >> j & l);
                        if (booleans[n4]) {
                           Vec3i vec3i = new Vec3i(n3 & 0xFF & 15, n3 >> 8, (n3 & 0xFF) >> 4);
                           biConsumer.accept(vec3i, (BlockState)palette.valueFor(n4));
                        }

                        n3++;
                        j += n;
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void scanChunk(ChunkPos chunkPos, Predicate<BlockState> predicate, Consumer<HashMap<BlockPos, BlockState>> consumer) {
      LevelChunk levelChunk;
      if (!(levelChunk = Globals.mc.level.getChunk(chunkPos.x, chunkPos.z)).isEmpty()) {
         int n = WorldUtils.getMinY();
         HashMap map = new HashMap();

         for (int i = 0; i < levelChunk.getSections().length; i++) {
            LevelChunkSection levelChunkSection;
            if ((levelChunkSection = levelChunk.getSections()[i]) != null && !levelChunkSection.hasOnlyAir()) {
               int n2 = n + i * 16;
               scanSection(levelChunkSection, predicate, (a, b) -> {
                  Vec3i vec3i = a;
                  BlockPos pos = new BlockPos(chunkPos.getMinBlockX() + vec3i.getX(), n2 + vec3i.getY(), chunkPos.getMinBlockZ() + vec3i.getZ());
                  map.put(pos, b);
               });
            }
         }

         consumer.accept(map);
      }
   }

   private static BlockState[] getPaletteStates(Palette<BlockState> palette) {
      Palette palette2 = palette;
      if (palette2 instanceof GlobalPalette) {
         return null;
      }

      FriendlyByteBuf friendlyByteBuf = new FriendlyByteBuf(Unpooled.buffer());
      palette2.write(friendlyByteBuf, Block.BLOCK_STATE_REGISTRY);
      int n;
      BlockState[] blockStates = new BlockState[n = friendlyByteBuf.readVarInt()];

      for (int i = 0; i < n; ) {
         int n2 = i;
         BlockState state = Block.BLOCK_STATE_REGISTRY.byId(friendlyByteBuf.readVarInt());
         i++;
         blockStates[n2] = state;
      }

      return blockStates;
   }

   @Override
   public void reloadChunks() {
      Iterator it = WorldUtils.getChunks().iterator();

      while (it.hasNext()) {
         LevelChunk levelChunk = (LevelChunk)it.next();
         ConcurrentNavigableMap concurrentNavigableMap = this.pendingChunks;
         ChunkPos chunkPos = levelChunk.getPos();
         concurrentNavigableMap.putIfAbsent(chunkPos, true);
      }
   }

   public void processChunk(ChunkPos chunkPos, boolean flag) {
      Iterator it = this.linkedHashSet.iterator();

      while (it.hasNext()) {
         IChunkProcessor$Processee processee;
         if ((processee = (IChunkProcessor$Processee)it.next()).isActive()) {
            processee.process(chunkPos, flag);
         }
      }
   }

   public static double getChunkDistanceSq(ChunkPos chunkPos) {
      return Globals.mc.player == null ? 0.0 : Globals.mc.player.distanceToSqr(chunkPos.getMinBlockX(), Globals.mc.player.getY(), chunkPos.getMinBlockZ());
   }

   @Subscribe
   private void onChunkUnload(EventChunk$Unload unload) {
      this.pendingChunks.remove(unload.getChunkPos());
   }

   @Subscribe(stage = Stage.POST)
   private void onRender2D(EventRender2D event) {
      if (Globals.mc.level != null && Globals.mc.player != null) {
         for (int i = 0; i < this.workers.length; i++) {
            if (this.pendingChunks.isEmpty()) {
               return;
            }

            if (!this.hasActiveTasks()) {
               return;
            }

            if (this.workers[i] == null || this.workers[i] != null && this.workers[i].isDone()) {
               Entry entry;
               ChunkPos chunkPos = (ChunkPos)(entry = this.pendingChunks.pollFirstEntry()).getKey();
               this.workers[i] = CryptoUtils.submitIoTask(() -> this.processChunk(chunkPos, (Boolean)entry.getValue()));
            }
         }
      } else {
         this.pendingChunks.clear();
      }
   }

   @Override
   public void registerProcessee(IChunkProcessor$Processee processee) {
      this.linkedHashSet.add(processee);
   }

   public ChunkProcessorImpl() {
      this.pendingChunks = new ConcurrentSkipListMap<>(Comparator.comparing(ChunkProcessorImpl::getChunkDistanceSq));
      this.workers = new Future[4];
      RusherHackClient.eventBus.subscribe(this);
   }

   private static boolean[] buildPalettePredicateTable(Predicate<BlockState> predicate, Palette<BlockState> palette) {
      Predicate predicate2 = predicate;
      BlockState[] blockStates;
      if ((blockStates = getPaletteStates(palette)) == null) {
         return buildGlobalPredicateTable(predicate2);
      }

      int n;
      boolean[] booleans = new boolean[n = blockStates.length];

      for (int i = 0; i < n; ) {
         BlockState state = blockStates[i];
         int n2 = i;
         boolean flag = predicate2.test(state);
         i++;
         booleans[n2] = flag;
      }

      return booleans;
   }

   @Subscribe(stage = Stage.POST)
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundBlockUpdatePacket) {
         BlockPos pos = ((ClientboundBlockUpdatePacket)packet).getPos();
         ConcurrentNavigableMap concurrentNavigableMap = this.pendingChunks;
         ChunkPos chunkPos = new ChunkPos(pos);
         concurrentNavigableMap.put(chunkPos, true);
      } else {
         Packet packet2;
         if ((packet2 = receive.getPacket()) instanceof ClientboundSectionBlocksUpdatePacket) {
            var val = (ClientboundSectionBlocksUpdatePacket & IMixinClientboundSectionBlocksUpdatePacket)packet2;
            ConcurrentNavigableMap concurrentNavigableMap2 = this.pendingChunks;
            ChunkPos chunkPos2 = val.getSectionPos().chunk();
            concurrentNavigableMap2.put(chunkPos2, true);
         }
      }
   }

   public boolean hasActiveTasks() {
      Iterator it = this.linkedHashSet.iterator();

      while (it.hasNext()) {
         if (((IChunkProcessor$Processee)it.next()).isActive()) {
            return true;
         }
      }

      return false;
   }

   @Subscribe
   private void onChunkLoad(EventChunk$Load load) {
      this.pendingChunks.put(load.getChunkPos(), false);
      int n = -1;
      int n2 = n;

      while (true) {
         if (n2 > 1) {
            return;
         }

         int n3;
         int n4 = n3 = -1;

         while (true) {
            if (n4 > 1) {
               n2 = ++n;
               break;
            }

            int n5 = load.getChunkPos().x + n;
            int n6 = load.getChunkPos().z + n3;
            ChunkPos chunkPos = new ChunkPos(n5, n6);
            LevelChunk levelChunk;
            if (!this.pendingChunks.containsKey(chunkPos) && (levelChunk = Globals.mc.level.getChunkSource().getChunkNow(n5, n6)) != null && !levelChunk.isEmpty()) {
               this.pendingChunks.put(chunkPos, true);
            }

            n4 = ++n3;
         }
      }
   }
}
