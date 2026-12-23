package org.rusherhack.client.impl.util.enums;

public enum ColorChannel {
   RED,
   GREEN,
   BLUE,
   ALPHA;

   private static final ColorChannel[] $VALUES = $values();

   static {
   }

   private static ColorChannel[] $values() {
      ColorChannel[] colorChannels = new ColorChannel[]{RED, null, null, null};
      colorChannels[1] = GREEN;
      colorChannels[2] = BLUE;
      colorChannels[3] = ALPHA;
      return colorChannels;
   }
}
