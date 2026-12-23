package org.rusherhack.client.api.utils;

import net.minecraft.world.entity.EquipmentSlot;

public final class InventoryUtils$1 {
   public static final int[] $SwitchMap$net$minecraft$world$entity$EquipmentSlot = new int[EquipmentSlot.values().length];

   static {
      try {
         $SwitchMap$net$minecraft$world$entity$EquipmentSlot[EquipmentSlot.MAINHAND.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         $SwitchMap$net$minecraft$world$entity$EquipmentSlot[EquipmentSlot.OFFHAND.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         $SwitchMap$net$minecraft$world$entity$EquipmentSlot[EquipmentSlot.HEAD.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }

      try {
         $SwitchMap$net$minecraft$world$entity$EquipmentSlot[EquipmentSlot.CHEST.ordinal()] = 4;
      } catch (NoSuchFieldError e4) {
      }

      try {
         $SwitchMap$net$minecraft$world$entity$EquipmentSlot[EquipmentSlot.LEGS.ordinal()] = 5;
      } catch (NoSuchFieldError e5) {
      }

      try {
         $SwitchMap$net$minecraft$world$entity$EquipmentSlot[EquipmentSlot.FEET.ordinal()] = 6;
      } catch (NoSuchFieldError e6) {
      }
   }
}
