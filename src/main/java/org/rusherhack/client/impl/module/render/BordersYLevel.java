package org.rusherhack.client.impl.module.render;
public enum BordersYLevel {
   VOID,
   SKY,
   PLAYER;

   private static final BordersYLevel[] $VALUES = $values();

   private static BordersYLevel[] $values() {
      BordersYLevel[] bordersYLevels = new BordersYLevel[]{VOID, null, null};
      bordersYLevels[1] = SKY;
      bordersYLevels[2] = PLAYER;
      return bordersYLevels;
   }

   static {
   }
}
