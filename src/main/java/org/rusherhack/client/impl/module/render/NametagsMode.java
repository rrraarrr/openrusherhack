package org.rusherhack.client.impl.module.render;
public enum NametagsMode {
   ON,
   BELOW;

   private static final NametagsMode[] $VALUES = $values();

   static {
   }

   private static NametagsMode[] $values() {
      NametagsMode[] nametagsModes = new NametagsMode[]{ON, null};
      nametagsModes[1] = BELOW;
      return nametagsModes;
   }
}
