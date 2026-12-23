package org.rusherhack.client.api.events.world;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.rusherhack.core.event.stage.Stage;

public final class EventChunk$Load extends EventChunk {
   private final LevelChunk chunk;

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public LevelChunk getChunk() {
      return this.chunk;
   }

   public EventChunk$Load(ChunkPos chunkPos, LevelChunk levelChunk) {
      super(chunkPos);

      this.chunk = levelChunk;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.POST;
   }
}
