package org.rusherhack.mixin.duck;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormatElement.Type;
import com.mojang.blaze3d.vertex.VertexFormatElement.Usage;

public interface ExtBufferBuilder extends VertexConsumer {
   VertexFormatElement OUTLINE_COLOR_VERTEX_ATTRIBUTE_ELEMENT = VertexFormatElement.register(61, 0, Type.UBYTE, Usage.COLOR, 4);
   VertexFormatElement RADIUS_VERTEX_ATTRIBUTE_ELEMENT = VertexFormatElement.register(60, 0, Type.FLOAT, Usage.GENERIC, 1);
   VertexFormatElement DIMENSIONS_VERTEX_ATTRIBUTE_ELEMENT = VertexFormatElement.register(63, 0, Type.FLOAT, Usage.GENERIC, 2);
   VertexFormatElement LOCAL_COORD_VERTEX_ATTRIBUTE_ELEMENT = VertexFormatElement.register(62, 0, Type.FLOAT, Usage.GENERIC, 2);

   VertexConsumer rusherhack$setLocalCoord(float f, float f2);

   VertexConsumer rusherhack$setRadius(float f);

   VertexConsumer rusherhack$setDimensions(float f, float f2);

   VertexConsumer rusherhack$setOutlineColor(int n);
}
