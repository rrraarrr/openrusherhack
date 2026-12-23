package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.manager.TestSubCommand;
import org.rusherhack.client.impl.setting.TestCommandOption;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.setting.Setting;

public final class TestCommand extends Command {
   private final boolean flag;

   public TestCommand() {
      super("test", "Testing command");

      this.flag = true;
      this.registerSubCommand(new TestSubCommand(this, "exdee", "does the ex-dee"));
   }

   @CommandExecutor
   @CommandExecutor$Argument("enum")
   private String execute(TestCommandOption testCommandOption) {
      return "Tested " + testCommandOption.name();
   }
}
