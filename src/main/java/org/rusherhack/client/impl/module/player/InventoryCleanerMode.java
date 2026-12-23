package org.rusherhack.client.impl.module.player;
public enum InventoryCleanerMode {
   BLACKLIST,
   WHITELIST;

   private static final InventoryCleanerMode[] $VALUES = $values();

   private static InventoryCleanerMode[] $values() {
      InventoryCleanerMode[] inventoryCleanerModes = new InventoryCleanerMode[]{BLACKLIST, null};
      inventoryCleanerModes[1] = WHITELIST;
      return inventoryCleanerModes;
   }

   static {
   }
}
