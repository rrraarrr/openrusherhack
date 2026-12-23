package org.rusherhack.mixin.mixins.common.render.blaze3d;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import org.lwjgl.system.MemoryUtil;
import org.rusherhack.mixin.duck.ExtBufferBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BufferBuilder.class)
public abstract class MixinBufferBuilder implements ExtBufferBuilder {
   @Shadow
   private static void putRgba(long l, int n) {
   }

   @Shadow
   protected abstract long beginElement(VertexFormatElement vertexFormatElement);

   @Override
   public VertexConsumer rusherhack$setRadius(float f) {
      long l = this.beginElement(RADIUS_VERTEX_ATTRIBUTE_ELEMENT);
      if (l != -1L) {
         MemoryUtil.memPutFloat(l, f);
      }

      return BufferBuilder.class.cast(this);
   }

   @Override
   public VertexConsumer rusherhack$setOutlineColor(int n) {
      long l = this.beginElement(OUTLINE_COLOR_VERTEX_ATTRIBUTE_ELEMENT);
      if (l != -1L) {
         putRgba(l, n);
      }

      return BufferBuilder.class.cast(this);
   }

   @Override
   public VertexConsumer rusherhack$setLocalCoord(float f, float f2) {
      long l = this.beginElement(LOCAL_COORD_VERTEX_ATTRIBUTE_ELEMENT);
      if (l != -1L) {
         MemoryUtil.memPutFloat(l, f);
         MemoryUtil.memPutFloat(l + 4L, f2);
      }

      return BufferBuilder.class.cast(this);
   }

   @Override
   public VertexConsumer rusherhack$setDimensions(float f, float f2) {
      long l = this.beginElement(DIMENSIONS_VERTEX_ATTRIBUTE_ELEMENT);
      if (l != -1L) {
         MemoryUtil.memPutFloat(l, f);
         MemoryUtil.memPutFloat(l + 4L, f2);
      }

      return BufferBuilder.class.cast(this);
   }
}
