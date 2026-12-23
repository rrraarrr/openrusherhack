package org.rusherhack.client.impl.hud;
public enum BindListHudFilter {
   NONE,
   ENABLED,
   DISABLED;

   private static final BindListHudFilter[] $VALUES = $values();

   static {
   }

   private static BindListHudFilter[] $values() {
      BindListHudFilter[] bindListHudFilters = new BindListHudFilter[]{NONE, null, null};
      bindListHudFilters[1] = ENABLED;
      bindListHudFilters[2] = DISABLED;
      return bindListHudFilters;
   }
}
