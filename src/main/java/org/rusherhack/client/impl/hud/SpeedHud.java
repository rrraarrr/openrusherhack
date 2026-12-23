package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.module.movement.Speed;
import org.rusherhack.client.impl.module.world.TimerModule;

import java.util.LinkedList;
import java.util.OptionalDouble;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.MathUtils;

public final class SpeedHud extends TextHudElement {
   private double currentSpeed;
   private final EnumSetting<SpeedHudMeasurement> measurement = new EnumSetting<>("Measurement", SpeedHudMeasurement.BPS);
   private final LinkedList<Double> doubleList;
   private final NumberSetting<Double> time = new NumberSetting<>("Time", 2.0, 0.5, 10.0);
   private final BooleanSetting average = new BooleanSetting("Average", false);

   @Override
   public String getText() {
      String str = MathUtils.round(this.currentSpeed, 2) + " b/s";
      double d = this.currentSpeed * 3.6;
      String str2 = MathUtils.round(d, 1) + " km/h";
      switch ((SpeedHudMeasurement)this.measurement.getValue()) {
         case BPS:
            return str;
         case KMH:
            return str2;
         case BOTH:
            return str2 + " (" + str + ")";
         default:
            throw new MatchException(null, null);
      }
   }

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      double d = PlayerUtils.getCurrentSpeed() * TimerModule.timerSpeed * 20.0;
      SpeedHud speedHud = this;
      this.doubleList.add(d);

      while (speedHud.doubleList.size() > this.time.getValue() * 20.0) {
         speedHud = this;
         this.doubleList.removeFirst();
      }

      OptionalDouble opt;
      if ((Boolean)this.average.getValue() && (opt = this.doubleList.stream().mapToDouble(Number::doubleValue).average()).isPresent()) {
         d = opt.getAsDouble();
      }

      this.currentSpeed = d;
   }

   public SpeedHud() {
      super("Speed");
      this.doubleList = new LinkedList<>();
      this.currentSpeed = 0.0;
      this.setDescription("The player's current speed");
      this.average.addSubSettings(new Setting[]{this.time});
      this.registerSettings(this.measurement, this.average);
   }
}
