package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.hud.LogoHud;
import org.rusherhack.client.impl.module.client.Background;

import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.core.command.annotations.CommandExecutor;

public final class BackgroundCommand extends ModuleCommand {
   public BackgroundCommand(Background background, IModule module) {
      super(module);
   }

   @CommandExecutor(subCommand = "reload")
   private String reload() {
      LogoHud.INSTANCE.reloadLogo();
      return "Reloaded";
   }
}
