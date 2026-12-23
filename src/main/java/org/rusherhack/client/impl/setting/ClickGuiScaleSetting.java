package org.rusherhack.client.impl.setting;

import org.rusherhack.core.setting.NumberSetting;

public final class ClickGuiScaleSetting extends NumberSetting<Float> {
   public ClickGuiScaleSetting(String str, String str2, Float f, Float f2, Float f3) {
      super(str, str2, f, f2, f3);
   }

   public Float getMaxScale() {
      return (Float)this.getValue();
   }

   public Float getMinScale() {
      return (Float)this.getValue();
   }

   @Override
   public java.lang.Float getMinimum() { return this.getMinScale(); }
   @Override
   public java.lang.Float getMaximum() { return this.getMaxScale(); }
}
