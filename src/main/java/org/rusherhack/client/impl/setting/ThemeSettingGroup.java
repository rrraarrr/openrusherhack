package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.client.ThemeModule;

import org.rusherhack.core.setting.NullSetting;

public final class ThemeSettingGroup extends NullSetting {
   @Override
   public boolean shouldSerialize(boolean flag) {
      return false;
   }

   public ThemeSettingGroup(ThemeModule themeModule, String str) {
      super(str);
   }
}
