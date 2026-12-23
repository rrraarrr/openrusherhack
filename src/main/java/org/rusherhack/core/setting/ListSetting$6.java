package org.rusherhack.core.setting;

import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;

public final class ListSetting$6 extends AbstractCommand {
   public final ListSetting this$0;

   @CommandExecutor
   private String clear() {
      this.this$0.getList().clear();
      return String.format("%s cleared", new Object[]{this.this$0.getDisplayString()});
   }

   public ListSetting$6(ListSetting listSetting, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.this$0 = listSetting;
   }
}
