package org.rusherhack.mixin.util;

import com.mojang.blaze3d.font.GlyphInfo;
import net.minecraft.client.gui.font.TextRenderable.Styled;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;

public final class ControlCharacterGlyph implements BakedGlyph {
   private final GlyphInfo glyphInfo;
   public static final ControlCharacterGlyph INSTANCE = new ControlCharacterGlyph(9.0F);

   @Override
   public Styled createGlyph(float f, float f2, int n, int n2, Style style, float f3, float f4) {
      MissingGlyphRenderable.getInverseOpaqueFlag();
      float f5 = this.glyphInfo.getAdvance(style.isBold());
      return new MissingGlyphRenderable(f, f2, f5, style);
   }

   @Override
   public GlyphInfo info() {
      return this.glyphInfo;
   }

   private ControlCharacterGlyph(float f) {
      this.glyphInfo = GlyphInfo.simple(f);
   }
}
