package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.impl.module.movement.Speed;

import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventTimerSpeed;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class TimerModule extends ToggleableModule {
   private final BooleanSetting tPSSync = new BooleanSetting("TPS Sync", false);
   public static float timerSpeed = 1.0F;
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 2.0F, 0.1F, 10.0F).incremental(0.1F);

   @Override
   public String getMetadata() {
      return String.valueOf(timerSpeed);
   }

   @Override
   public boolean isListening() {
      return true;
   }

   public TimerModule() {
      super("Timer", "Speeds up the game", ModuleCategory.WORLD);
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "speed", () -> timerSpeed);
      this.registerSettings(this.speed, this.tPSSync);
   }

   @Subscribe(stage = Stage.PRE)
   private void onRender2D(EventRender2D event) {
      if (Globals.mc.player != null && Globals.mc.level != null) {
         EventTimerSpeed event2 = new EventTimerSpeed(1.0F);
         RusherHackClient.eventBus.post(event2);
         timerSpeed = event2.getSpeed();
         if (!event2.shouldOverrideTimer() && this.isToggled()) {
            if ((Boolean)this.tPSSync.getValue()) {
               timerSpeed = ServerState.serverState.getTPS() / 20.0F;
            } else {
               timerSpeed = timerSpeed * this.speed.getValue();
            }
         }

         timerSpeed = Math.max(timerSpeed, 0.01F);
      } else {
         timerSpeed = 1.0F;
      }
   }

   @Override
   public void onDisable() {
      timerSpeed = 1.0F;
   }
}
