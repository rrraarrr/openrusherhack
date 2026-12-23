package org.rusherhack.core.setting;

import java.util.Optional;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class EnumSetting$1<T extends Enum<T>> extends Setting$SettingCommand<EnumSetting<T>> {
   public EnumSetting$1(EnumSetting setting, AbstractCommand cmd, EnumSetting setting2) {
      super(cmd, setting2);
   }

   @CommandExecutor
   @CommandExecutor$Argument("value")
   private String execute(Optional<Setting$ValueHolder> opt) {
      if (opt.isPresent()) {
         ((EnumSetting)super.setting).setValueObj(((Setting$ValueHolder)opt.get()).value());
      } else {
         ((EnumSetting)super.setting).increment();
      }

      Object[] args = new Object[]{((EnumSetting)super.setting).getName(), null};
      args[1] = ((EnumSetting)super.setting).getDisplayValue();
      return String.format("Set %s to %s", args);
   }
}
