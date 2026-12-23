package org.rusherhack.core.command.exceptions;

public class ArgumentException extends CommandException {
   @Override
   public boolean shouldPrintSyntax() {
      if (this.getContext() != null) {
         return true;
      } else {
         return false;
      }
   }

   public ArgumentException(String str, Throwable t) {
      super(str, t);
   }

   public ArgumentException(String str) {
      super(str);
   }
}
