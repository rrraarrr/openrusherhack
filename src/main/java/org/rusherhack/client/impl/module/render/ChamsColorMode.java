package org.rusherhack.client.impl.module.render;
public enum ChamsColorMode {
   STATIC,
   CUSTOM;

   private static final ChamsColorMode[] $VALUES = $values();

   private static ChamsColorMode[] $values() {
      ChamsColorMode[] chamsColorModes = new ChamsColorMode[]{STATIC, null};
      chamsColorModes[1] = CUSTOM;
      return chamsColorModes;
   }

   static {
   }
}
