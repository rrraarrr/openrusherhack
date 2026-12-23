package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.module.chat.Spammer;

import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.core.command.annotations.CommandExecutor;

public final class SpammerCommand extends ModuleCommand {
   public final Spammer spammer;

   @Override
   public boolean isHidden() {
      return false;
   }

   @CommandExecutor(subCommand = "reload")
   public String reload() {
      this.spammer.reloadMessages(false);
      this.spammer.refreshFiles();
      return "Reloaded spammer file";
   }

   public SpammerCommand(Spammer spammer2, IModule module) {
      super(module);
      this.spammer = spammer2;
   }
}
