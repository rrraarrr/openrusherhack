package org.rusherhack.client.impl.module.combat;
public enum AutoCrystalStrictDir {
   OFF,
   NORMAL,
   STRICT;

   private static final AutoCrystalStrictDir[] $VALUES = $values();

   static {
   }

   private static AutoCrystalStrictDir[] $values() {
      AutoCrystalStrictDir[] autoCrystalStrictDirs = new AutoCrystalStrictDir[]{OFF, null, null};
      autoCrystalStrictDirs[1] = NORMAL;
      autoCrystalStrictDirs[2] = STRICT;
      return autoCrystalStrictDirs;
   }
}
