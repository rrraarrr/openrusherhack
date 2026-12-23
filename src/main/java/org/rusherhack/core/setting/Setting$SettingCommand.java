package org.rusherhack.core.setting;

import org.rusherhack.core.command.AbstractCommand;

public class Setting$SettingCommand<T extends Setting<?>> extends AbstractCommand {
   public final T setting;

   @Override
   public boolean isHidden() {
      return true;
   }

   public Setting$SettingCommand(AbstractCommand cmd, T t) {
      super(cmd, t.getFullName().toLowerCase(), t.getDescription());
      this.setting = (T)t;
   }

   public T getSetting() {
      return this.setting;
   }
}
