package org.rusherhack.client.impl.module.render;
public enum NametagsColorMode {
   STATIC,
   DYNAMIC,
   RELATIONS;

   private static final NametagsColorMode[] $VALUES = $values();

   static {
   }

   private static NametagsColorMode[] $values() {
      NametagsColorMode[] nametagsColorModes = new NametagsColorMode[]{STATIC, null, null};
      nametagsColorModes[1] = DYNAMIC;
      nametagsColorModes[2] = RELATIONS;
      return nametagsColorModes;
   }
}
