package org.rusherhack.client.impl.module.render;
public enum NametagsHealth {
   OFF,
   HP,
   PERCENTAGE;

   private static final NametagsHealth[] $VALUES = $values();

   private static NametagsHealth[] $values() {
      NametagsHealth[] nametagsHealths = new NametagsHealth[]{OFF, null, null};
      nametagsHealths[1] = HP;
      nametagsHealths[2] = PERCENTAGE;
      return nametagsHealths;
   }

   static {
   }
}
