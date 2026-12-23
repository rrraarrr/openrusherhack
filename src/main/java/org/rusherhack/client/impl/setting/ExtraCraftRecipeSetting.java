package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.misc.ExtraCraft;

import org.rusherhack.core.setting.StringSetting;

public final class ExtraCraftRecipeSetting extends StringSetting {
   @Override
   public String getDisplayValue() {
      return super.getDisplayValue().replace("minecraft:", "");
   }

   public ExtraCraftRecipeSetting(ExtraCraft extraCraft, String str, String str2) {
      super(str, str2);
   }
}
