package org.rusherhack.core.setting;

import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class ListSetting$4 extends AbstractCommand {
   public final ListSetting this$0;

   @CommandExecutor
   @CommandExecutor$Argument("element")
   public String remove(Object obj) {
      String str = this.this$0.getElementDisplayName(obj);
      if (this.this$0.remove(obj)) {
         Object[] args = new Object[]{str, null};
         args[1] = this.this$0.getDisplayString();
         return String.format("Removed %s from the %s list", args);
      } else {
         Object[] args2 = new Object[]{str, null};
         args2[1] = this.this$0.getDisplayString();
         return String.format("%s was not found in the %s list", args2);
      }
   }

   public ListSetting$4(ListSetting listSetting, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.this$0 = listSetting;
   }
}
