package org.rusherhack.core.command.exceptions;

import org.rusherhack.core.command.processing.CommandProcessingSink;
import org.rusherhack.core.setting.Setting;

public class CommandException extends RuntimeException {
   private CommandProcessingSink commandProcessingSink = null;

   public void setContext(CommandProcessingSink sink) {
      this.commandProcessingSink = sink;
   }

   public CommandException(String str, CommandProcessingSink sink) {
      super(str);

      this.commandProcessingSink = null;
      this.commandProcessingSink = sink;
   }

   public CommandException(String str) {
      super(str);
   }

   public boolean shouldPrintSyntax() {
      return false;
   }

   public CommandProcessingSink getContext() {
      return this.commandProcessingSink;
   }

   public CommandException(String str, CommandProcessingSink sink, Throwable t) {
      super(str, t);

      this.commandProcessingSink = null;
      this.commandProcessingSink = sink;
   }

   public CommandException(String str, Throwable t) {
      super(str, t);
   }
}
