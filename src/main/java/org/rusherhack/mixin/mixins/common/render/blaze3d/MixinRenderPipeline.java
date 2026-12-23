package org.rusherhack.mixin.mixins.common.render.blaze3d;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import org.rusherhack.mixin.duck.ExtRenderPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(RenderPipeline.class)
public abstract class MixinRenderPipeline implements ExtRenderPipeline {
   @Unique
   private boolean rusherhack$lineSmooth;

   @Override
   public void rusherhack$setLineSmooth(boolean flag) {
      this.rusherhack$lineSmooth = flag;
   }

   @Override
   public boolean rusherhack$getLineSmooth() {
      return this.rusherhack$lineSmooth;
   }
}
