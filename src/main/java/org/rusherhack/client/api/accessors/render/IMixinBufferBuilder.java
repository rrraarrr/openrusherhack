package org.rusherhack.client.api.accessors.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BufferBuilder.class)
public interface IMixinBufferBuilder {
   @Accessor("building")
   boolean isBuilding();

   @Accessor("buffer")
   ByteBufferBuilder getBuffer();

   @Accessor("vertexPointer")
   long getVertexPointer();

   @Invoker("beginVertex")
   long invokeBeginVertex();

   @Accessor("format")
   VertexFormat getFormat();
}
