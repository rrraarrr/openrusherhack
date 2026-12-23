package org.rusherhack.client.impl.module.movement;
public enum InventoryMoveMode {
   NEW_GRIM,
   NCP,
   VANILLA;

   private static final InventoryMoveMode[] $VALUES = $values();

   private static InventoryMoveMode[] $values() {
      InventoryMoveMode[] inventoryMoveModes = new InventoryMoveMode[]{NEW_GRIM, null, null};
      inventoryMoveModes[1] = NCP;
      inventoryMoveModes[2] = VANILLA;
      return inventoryMoveModes;
   }

   static {
   }
}
