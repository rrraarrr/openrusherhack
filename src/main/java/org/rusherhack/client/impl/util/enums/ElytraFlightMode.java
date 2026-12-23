package org.rusherhack.client.impl.util.enums;
import org.rusherhack.client.impl.module.movement.Speed;

import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public enum ElytraFlightMode {
   CONTROL(0.5, 2.3),
   FIREWORK(0.1, 2.0),
   BOOST(0.1, 2.0),
   PACKET(1.0, 5.5),
   BOUNCE(0.1, 2.0),
   PITCH_PILOT(0.1, 2.0),
   OFF(0.0, 0.0);

   public final NumberSetting<Double> accelerationSpeed;
   public final NumberSetting<Double> accelerationMaxSpeed;
   private static final ElytraFlightMode[] $VALUES = $values();
   public final BooleanSetting acceleration = new BooleanSetting("Acceleration", "Get to a higher speed faster", false);

   ElytraFlightMode(double d, double d2) {
      this.accelerationSpeed = new NumberSetting<>("Speed", "Acceleration factor", d, 0.01, 1.0).incremental(0.1);
      this.accelerationMaxSpeed = new NumberSetting<>("MaxSpeed", d2, 1.0, 10.0).incremental(0.1);
      this.acceleration.addSubSettings(this.accelerationSpeed, this.accelerationMaxSpeed);
   }

   static {
   }

   private static ElytraFlightMode[] $values() {
      ElytraFlightMode[] elytraFlightModes = new ElytraFlightMode[]{CONTROL, null, null, null, null, null, null};
      elytraFlightModes[1] = FIREWORK;
      elytraFlightModes[2] = BOOST;
      elytraFlightModes[3] = PACKET;
      elytraFlightModes[4] = BOUNCE;
      elytraFlightModes[5] = PITCH_PILOT;
      elytraFlightModes[6] = OFF;
      return elytraFlightModes;
   }
}
