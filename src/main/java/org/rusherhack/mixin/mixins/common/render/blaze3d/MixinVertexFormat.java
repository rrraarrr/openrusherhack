package org.rusherhack.mixin.mixins.common.render.blaze3d;

import com.mojang.blaze3d.vertex.VertexFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(VertexFormat.class)
public class MixinVertexFormat {
   @ModifyConstant(method = "<init>", constant = @Constant(intValue = 32))
   private int onModifyVertexFormatElement(int n) {
      return 64;
   }
}
