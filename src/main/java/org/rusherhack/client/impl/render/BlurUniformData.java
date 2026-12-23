package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.buffers.Std140Builder;
import java.nio.ByteBuffer;
import net.minecraft.client.renderer.DynamicUniformStorage.DynamicUniform;

public record BlurUniformData(float value, float value2, float value3, float value4) implements DynamicUniform {
   public float getValue3() {
      return this.value3;
   }

   public float getValue2() {
      return this.value2;
   }

   public float getValue4() {
      return this.value4;
   }

   public float getValue() {
      return this.value;
   }

   @Override
   public void write(ByteBuffer byteBuffer) {
      Std140Builder.intoBuffer(byteBuffer).putVec2(this.value, this.value2).putVec2(this.value3, this.value4);
   }
}
