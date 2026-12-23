package org.rusherhack.core.setting;

import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class Setting$1<T> extends Setting$SettingCommand<Setting<T>> {

   public Setting$1(Setting setting, AbstractCommand cmd, Setting setting2) {
      super(cmd, setting2);
   }

   @CommandExecutor
   @CommandExecutor$Argument("value")
   private String execute(Setting$ValueHolder valueHolder) {
      super.setting.setValueObj(valueHolder.value());
      Object[] args = new Object[]{super.setting.getName(), null};
      args[1] = super.setting.getDisplayValue();
      return String.format("Set %s to %s", args);
   }
}
