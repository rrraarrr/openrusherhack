package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.command.TestCommand;

import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class TestSubCommand extends AbstractCommand {
   @CommandExecutor
   private String execute() {
      return "it works!";
   }

   @CommandExecutor
   @CommandExecutor$Argument("arg")
   private String executeWithArg(String str) {
      return "it works: " + str;
   }

   public TestSubCommand(TestCommand testCommand, String str, String str2) {
      super(str, str2);
   }
}
