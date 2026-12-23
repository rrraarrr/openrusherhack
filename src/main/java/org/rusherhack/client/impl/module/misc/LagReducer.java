package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class LagReducer extends ToggleableModule {
   public static LagReducer INSTANCE;
   public static final NumberSetting<Integer> fpsCap;

   static {
      long[] longs = new long[]{-3925278656011698146L, -7471752114323062684L};
      fpsCap = new NumberSetting<>("FpsCap", (int)longs[0], 5, (int)longs[1]).clampMin();
   }

   public LagReducer() {
      super("LagReducer", "Limits your FPS when you are not tabbed into the game", ModuleCategory.MISC);
      INSTANCE = this;
      this.registerSettings(new Setting[]{fpsCap});
   }
}
