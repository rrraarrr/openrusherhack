package org.rusherhack.client.impl.baritone;

import baritone.api.Settings.Setting;
import org.rusherhack.core.setting.BooleanSetting;

public final class BaritoneBooleanSetting extends BooleanSetting {
   public final Setting setting;

   public Boolean getSettingDefault() {
      return (Boolean)this.setting.defaultValue;
   }

   public Boolean getSettingValue() {
      return (Boolean)this.setting.value;
   }

   public BaritoneBooleanSetting(BaritoneModule baritoneModule, String str, Boolean flag, Setting setting2) {
      super(str, flag);
      this.setting = setting2;
   }

   public void setSettingValue(Boolean flag) {
      this.setting.value = flag;
   }

   @Override
   public java.lang.Boolean getValue() { return this.getSettingValue(); }
   @Override
   public java.lang.Boolean getDefaultValue() { return this.getSettingDefault(); }
   @Override
   public void setValue(java.lang.Boolean flag) { this.setSettingValue(flag); }
}
