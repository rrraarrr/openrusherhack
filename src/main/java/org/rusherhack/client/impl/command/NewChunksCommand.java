package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.module.world.NewChunks;

import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.core.command.annotations.CommandExecutor;

public final class NewChunksCommand extends ModuleCommand {
   public final NewChunks newChunks;

   @CommandExecutor(subCommand = "clear")
   private String clear() {
      this.newChunks.newChunksByDimension.clear();
      this.newChunks.chunkPosSet.clear();
      return "Cleared new chunk cache";
   }

   public NewChunksCommand(NewChunks newChunks2, IModule module) {
      super(module);
      this.newChunks = newChunks2;
   }
}
