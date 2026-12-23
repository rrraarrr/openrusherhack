package org.rusherhack.client.impl.module.client;

import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class RotationsModule extends Module {
   public final BooleanSetting placeFix;
   public static RotationsModule INSTANCE;
   public final BooleanSetting moveFix;
   private float lastYaw;
   private float lastPitch;

   public RotationsModule() {
      super("Rotations", "Control global rotation settings", ModuleCategory.CLIENT);
      this.moveFix = new BooleanSetting("MoveFix", "Fix rotations on strict servers like 2b2t", true);
      this.placeFix = new BooleanSetting("PlaceFix", "Fix block placements while your rotations are being spoofed", false);
      this.lastYaw = -999.0F;
      this.lastPitch = -999.0F;
      INSTANCE = this;
      this.registerSettings(new Setting[]{this.moveFix});
   }
}
