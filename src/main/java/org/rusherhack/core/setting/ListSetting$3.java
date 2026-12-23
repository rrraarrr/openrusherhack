package org.rusherhack.core.setting;

import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class ListSetting$3 extends AbstractCommand {
   public final ListSetting this$0;

   @CommandExecutor
   @CommandExecutor$Argument("element")
   public String add(Object obj) {
      this.this$0.add(obj);
      Object[] args = new Object[]{this.this$0.getElementDisplayName(obj), null};
      args[1] = this.this$0.getDisplayString();
      return String.format("Added %s to the %s list", args);
   }

   public ListSetting$3(ListSetting listSetting, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.this$0 = listSetting;
   }
}
