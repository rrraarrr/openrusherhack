package org.rusherhack.client.impl.render;

import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.Font.Provider;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import net.minecraft.network.chat.FontDescription;

public record FontSetProvider(FontSet fontSet) implements Provider {
   public FontSet getFontSet() {
      return this.fontSet;
   }

   @Override
   public EffectGlyph effect() {
      return this.fontSet.whiteGlyph();
   }

   @Override
   public GlyphSource glyphs(FontDescription fontDescription) {
      return this.fontSet.source(false);
   }
}
