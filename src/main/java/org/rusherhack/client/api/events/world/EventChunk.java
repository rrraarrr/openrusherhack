package org.rusherhack.client.api.events.world;

import net.minecraft.world.level.ChunkPos;
import org.rusherhack.core.event.type.Event;

public abstract class EventChunk extends Event {
   private final ChunkPos chunkPos;

   public ChunkPos getChunkPos() {
      return this.chunkPos;
   }

   public EventChunk(ChunkPos chunkPos2) {
      this.chunkPos = chunkPos2;
   }
}
