package org.rusherhack.core.command.exceptions;

import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class BadSyntaxException extends CommandException {
   public BadSyntaxException(String str) {
      super("Syntax error: " + str);
   }

   @Override
   public boolean shouldPrintSyntax() {
      if (this.getContext() != null) {
         return true;
      } else {
         return false;
      }
   }

   public BadSyntaxException(String str, CommandProcessingSink sink) {
      super("Syntax error: " + str, sink);
   }
}
