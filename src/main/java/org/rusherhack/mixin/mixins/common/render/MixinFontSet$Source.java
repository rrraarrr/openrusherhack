package org.rusherhack.mixin.mixins.common.render;

import net.minecraft.client.gui.font.FontSet.Source;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import org.rusherhack.mixin.util.ControlCharacterGlyph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Source.class)
public class MixinFontSet$Source {
   @Inject(method = "getGlyph", at = @At("HEAD"), cancellable = true)
   private void getCharacterGlyph(int n, CallbackInfoReturnable<BakedGlyph> cir) {
      if (n == 9 || n == 13) {
         cir.setReturnValue(ControlCharacterGlyph.INSTANCE);
      }
   }
}
