package org.rusherhack.client.impl.module.misc;
import net.minecraft.client.gui.screens.DeathScreen;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.impl.events.game.EventPlayerDeath;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class AutoRespawn extends ToggleableModule {
   private final Timer timer = new Timer();
   private final NumberSetting<Float> delay = new NumberSetting<>("Delay", 0.0F, 0.0F, 10.0F);
   private final BooleanSetting deathCoords = new BooleanSetting("DeathCoords", false);

   public AutoRespawn() {
      super("AutoRespawn", "Automatically respawn when you die", ModuleCategory.MISC);
      this.registerSettings(this.deathCoords, this.delay);
   }

   @Subscribe(stage = Stage.PRE)
   private void onUpdate(EventUpdate event) {
      if (Globals.mc.screen instanceof DeathScreen) {
         if (this.timer.passed(this.delay.getValue() * 1000.0F)) {
            Globals.mc.player.respawn();
            Globals.mc.setScreen(null);
            this.timer.reset();
            return;
         }
      } else {
         this.timer.reset();
      }
   }

   @Subscribe
   private void onPlayerDeath(EventPlayerDeath event) {
      if ((Boolean)this.deathCoords.getValue()) {
         Object[] args = new Object[]{(int)Globals.mc.player.getX(), null, null};
         args[1] = (int)Globals.mc.player.getY();
         args[2] = (int)Globals.mc.player.getZ();
         ChatUtils.print(String.format("You died at X:%d, Y:%d, Z:%d", args));
      }
   }
}
