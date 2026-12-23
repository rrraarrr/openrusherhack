package org.rusherhack.client.impl.module.render;
public enum ESPMode {
   SHADER,
   BOX,
   CSGO,
   IMAGE;

   private static final ESPMode[] $VALUES = $values();

   static {
   }

   private static ESPMode[] $values() {
      ESPMode[] espModes = new ESPMode[]{SHADER, null, null, null};
      espModes[1] = BOX;
      espModes[2] = CSGO;
      espModes[3] = IMAGE;
      return espModes;
   }
}
