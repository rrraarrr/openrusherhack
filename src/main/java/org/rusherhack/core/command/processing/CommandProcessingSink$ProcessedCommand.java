package org.rusherhack.core.command.processing;

import java.util.Map;
import org.rusherhack.core.command.CommandData;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.CommandData$MethodData;

public record CommandProcessingSink$ProcessedCommand(CommandData commandData, CommandData$MethodData commandData$MethodData, Map<CommandData$ArgumentData, Object> n) {
   public Map<CommandData$ArgumentData, Object> parsedArguments() {
      return this.n;
   }

   public CommandData commandData() {
      return this.commandData;
   }

   public CommandData$MethodData methodData() {
      return this.commandData$MethodData;
   }
}
