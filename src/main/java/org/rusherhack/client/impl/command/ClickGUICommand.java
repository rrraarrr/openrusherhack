package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.module.client.ClickGUI;

import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.core.command.annotations.CommandExecutor;

public final class ClickGUICommand extends ModuleCommand {
   public final ClickGUI clickGUI;

   public ClickGUICommand(ClickGUI clickGUI2, IModule module) {
      super(module);
      this.clickGUI = clickGUI2;
   }

   @CommandExecutor(subCommand = "reset")
   private String resetClickGui() {
      this.clickGUI.reset();
      return "Reset ClickGUI";
   }
}
