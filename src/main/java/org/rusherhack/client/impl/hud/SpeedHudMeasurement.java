package org.rusherhack.client.impl.hud;
public enum SpeedHudMeasurement {
   BPS,
   KMH,
   BOTH;

   private static final SpeedHudMeasurement[] $VALUES = $values();

   private static SpeedHudMeasurement[] $values() {
      SpeedHudMeasurement[] speedHudMeasurements = new SpeedHudMeasurement[]{BPS, null, null};
      speedHudMeasurements[1] = KMH;
      speedHudMeasurements[2] = BOTH;
      return speedHudMeasurements;
   }

   static {
   }
}
