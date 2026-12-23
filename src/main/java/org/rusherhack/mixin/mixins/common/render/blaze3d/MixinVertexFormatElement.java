package org.rusherhack.mixin.mixins.common.render.blaze3d;

import com.mojang.blaze3d.vertex.VertexFormatElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(VertexFormatElement.class)
public class MixinVertexFormatElement {
   @ModifyConstant(method = "<clinit>", constant = @Constant(intValue = 32))
   private static int onModifyVertexFormatElement(int n) {
      return 64;
   }
}
