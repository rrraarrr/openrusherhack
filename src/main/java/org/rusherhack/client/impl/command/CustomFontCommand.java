package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.module.client.CustomFont;

import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.IModule;

public final class CustomFontCommand extends ModuleCommand {
   public CustomFontCommand(CustomFont customFont, IModule module) {
      super(module);
   }

   @Override
   public boolean isHidden() {
      return false;
   }
}
