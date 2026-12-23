package org.rusherhack.client.impl.util.enums;

public enum ShaderRenderPattern {
   FLAT,
   DOTS,
   LINES;

   private static final ShaderRenderPattern[] $VALUES = $values();

   private static ShaderRenderPattern[] $values() {
      ShaderRenderPattern[] shaderRenderPatterns = new ShaderRenderPattern[]{FLAT, null, null};
      shaderRenderPatterns[1] = DOTS;
      shaderRenderPatterns[2] = LINES;
      return shaderRenderPatterns;
   }

   static {
   }
}
