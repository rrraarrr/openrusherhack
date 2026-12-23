package org.rusherhack.client.api.render;

import net.minecraft.core.Direction;

public final class IRenderer3D$1 {
   public static final int[] $SwitchMap$net$minecraft$core$Direction = new int[Direction.values().length];

   static {
      try {
         $SwitchMap$net$minecraft$core$Direction[Direction.DOWN.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         $SwitchMap$net$minecraft$core$Direction[Direction.UP.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         $SwitchMap$net$minecraft$core$Direction[Direction.NORTH.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }

      try {
         $SwitchMap$net$minecraft$core$Direction[Direction.SOUTH.ordinal()] = 4;
      } catch (NoSuchFieldError e4) {
      }

      try {
         $SwitchMap$net$minecraft$core$Direction[Direction.WEST.ordinal()] = 5;
      } catch (NoSuchFieldError e5) {
      }

      try {
         $SwitchMap$net$minecraft$core$Direction[Direction.EAST.ordinal()] = 6;
      } catch (NoSuchFieldError e6) {
      }
   }
}
