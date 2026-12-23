package org.rusherhack.client.impl.util.enums;

public enum AutoCrystalRenderMode {
   STATIC,
   SLIDE,
   FADE;

   private static final AutoCrystalRenderMode[] $VALUES = $values();

   private static AutoCrystalRenderMode[] $values() {
      AutoCrystalRenderMode[] autoCrystalRenderModes = new AutoCrystalRenderMode[]{STATIC, null, null};
      autoCrystalRenderModes[1] = SLIDE;
      autoCrystalRenderModes[2] = FADE;
      return autoCrystalRenderModes;
   }

   static {
   }
}
