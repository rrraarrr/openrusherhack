package org.rusherhack.client.impl.util.switchmap;

import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public final class AutoArmorSwitchMap {
   public static final int[] ints = new int[Operation.values().length];

   static {
      try {
         ints[Operation.ADD_VALUE.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[Operation.ADD_MULTIPLIED_BASE.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[Operation.ADD_MULTIPLIED_TOTAL.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }
   }
}
