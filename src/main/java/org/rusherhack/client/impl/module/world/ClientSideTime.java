package org.rusherhack.client.impl.module.world;
import java.time.Duration;
import java.time.LocalTime;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class ClientSideTime extends ToggleableModule {
   private final NumberSetting<Integer> time = new NumberSetting<>("Time", 6000, 0, 24000).setVisibility(() -> !(Boolean)this.realLife.getValue());
   public static ClientSideTime INSTANCE;
   private final BooleanSetting realLife = new BooleanSetting("RealLife", false);

   public ClientSideTime() {
      super("ClientSideTime", "Set the time client-side", ModuleCategory.WORLD);
      INSTANCE = this;
      this.registerSettings(this.realLife, this.time);
   }

   public long getTime() {
      if ((Boolean)this.realLife.getValue()) {
         long l;
         if ((l = (Duration.between(LocalTime.MIDNIGHT, LocalTime.now()).getSeconds() * 1000L / 60L / 60L - 6000L) % 24000L) < 0L) {
            l += 24000L;
         }

         return l;
      } else {
         return this.time.getValue().intValue();
      }
   }
}
