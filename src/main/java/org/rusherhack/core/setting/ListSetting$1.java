package org.rusherhack.core.setting;

import java.util.Optional;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class ListSetting$1<T> extends Setting$SettingCommand<ListSetting<T>> {
   public final ListSetting this$0;

   @CommandExecutor
   @CommandExecutor$Argument("true/false")
   private String toggle(Optional<Boolean> opt) {
      ListSetting listSetting = this.this$0;
      boolean flag = !this.this$0.isToggled();

      listSetting.setToggled(flag);
      Object[] args = new Object[]{((ListSetting)super.setting).getName(), null};
      args[1] = ((ListSetting)super.setting).getDisplayValue();
      return String.format("Set %s to %s", args);
   }

   public ListSetting$1(ListSetting listSetting, AbstractCommand cmd, ListSetting listSetting2) {
      super(cmd, listSetting2);
      this.this$0 = listSetting;
   }
}
