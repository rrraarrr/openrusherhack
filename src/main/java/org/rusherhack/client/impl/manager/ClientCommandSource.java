package org.rusherhack.client.impl.manager;

import org.rusherhack.core.command.CommandData;
import org.rusherhack.core.command.ICommandSource;

public final class ClientCommandSource implements ICommandSource {
   @Override
   public boolean validate(CommandData data) {
      return true;
   }

   ClientCommandSource() {
   }
}
