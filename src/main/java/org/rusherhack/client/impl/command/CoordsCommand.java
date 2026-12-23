package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.hud.PositionHud;

import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.exceptions.ValidationException;

public final class CoordsCommand extends Command {
   @CommandExecutor
   private String copyCoords() {
      long l = 12033806419064L;
      if (Globals.mc.level != null && Globals.mc.player != null) {
         Globals.mc.keyboardHandler.setClipboard(PositionHud.INSTANCE.getFormattedPosition());
         long l2 = 116277675884861480L ^ l;
         return "Copied coords to clipboard";
      } else {
         throw new ValidationException("You must be in-game to use this command.");
      }
   }

   public CoordsCommand() {
      super("coords", "Copy your current coords to your clipboard");
      String[] strings = new String[]{"pos", null, null};
      strings[1] = "position";
      strings[2] = "coordinates";
      this.addAliases(strings);
   }
}
