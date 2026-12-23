package org.rusherhack.client.impl.util.enums;

public enum EspChunkRenderMode {
   LINES,
   QUADS;

   private static final EspChunkRenderMode[] $VALUES = $values();

   static {
   }

   private static EspChunkRenderMode[] $values() {
      EspChunkRenderMode[] espChunkRenderModes = new EspChunkRenderMode[]{LINES, null};
      espChunkRenderModes[1] = QUADS;
      return espChunkRenderModes;
   }
}
