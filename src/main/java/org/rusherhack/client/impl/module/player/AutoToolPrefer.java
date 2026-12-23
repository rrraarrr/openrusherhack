package org.rusherhack.client.impl.module.player;
public enum AutoToolPrefer {
   SILKTOUCH,
   FORTUNE;

   private static final AutoToolPrefer[] $VALUES = $values();

   private static AutoToolPrefer[] $values() {
      AutoToolPrefer[] autoToolPrefers = new AutoToolPrefer[]{SILKTOUCH, null};
      autoToolPrefers[1] = FORTUNE;
      return autoToolPrefers;
   }

   static {
   }
}
