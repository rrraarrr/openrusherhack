package org.rusherhack.client.impl.module.world;
public enum FastPlaceMode {
   WHITELIST,
   BLACKLIST;

   private static final FastPlaceMode[] $VALUES = $values();

   static {
   }

   private static FastPlaceMode[] $values() {
      FastPlaceMode[] fastPlaceModes = new FastPlaceMode[]{WHITELIST, null};
      fastPlaceModes[1] = BLACKLIST;
      return fastPlaceModes;
   }
}
