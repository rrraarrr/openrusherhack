package org.rusherhack.client.impl.util.enums;

public enum InventoryHudMode {
   OFF,
   FULL,
   CUT;

   private static final InventoryHudMode[] $VALUES = $values();

   private static InventoryHudMode[] $values() {
      InventoryHudMode[] inventoryHudModes = new InventoryHudMode[]{OFF, null, null};
      inventoryHudModes[1] = FULL;
      inventoryHudModes[2] = CUT;
      return inventoryHudModes;
   }

   static {
   }
}
