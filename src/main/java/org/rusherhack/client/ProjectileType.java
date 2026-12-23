package org.rusherhack.client;

public enum ProjectileType {
   THROWN_ITEM,
   FISHING_HOOK,
   OTHER;

   private static final ProjectileType[] $VALUES = $values();

   private static ProjectileType[] $values() {
      ProjectileType[] projectileTypes = new ProjectileType[]{THROWN_ITEM, null, null};
      projectileTypes[1] = FISHING_HOOK;
      projectileTypes[2] = OTHER;
      return projectileTypes;
   }

   static {
   }
}
