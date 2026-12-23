package org.rusherhack.core.setting;

import java.util.Optional;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class BooleanSetting$1 extends Setting$SettingCommand<BooleanSetting> {
   @CommandExecutor
   @CommandExecutor$Argument("true/false")
   private String execute(Optional<Boolean> opt) {
      BooleanSetting setting = (BooleanSetting)super.setting;
      boolean flag = !(Boolean)((BooleanSetting)super.setting).getValue();

      setting.setValue(opt.orElse(flag));
      Object[] args = new Object[]{((BooleanSetting)super.setting).getName(), null};
      args[1] = ((BooleanSetting)super.setting).getDisplayValue();
      return String.format("Set %s to %s", args);
   }

   public BooleanSetting$1(BooleanSetting setting, AbstractCommand cmd, BooleanSetting setting2) {
      super(cmd, setting2);
   }
}
