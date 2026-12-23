package org.rusherhack.client.impl.util;

import com.mojang.blaze3d.buffers.Std140Builder;
import java.nio.ByteBuffer;
import net.minecraft.client.renderer.DynamicUniformStorage.DynamicUniform;

public record MainMenuShaderUniforms(float value, float value2, float value3, float value4, float value5) implements DynamicUniform {
   @Override
   public void write(ByteBuffer byteBuffer) {
      Std140Builder.intoBuffer(byteBuffer).putFloat(this.value).putVec2(this.value2, this.value3).putVec2(this.value4, this.value5);
   }

   public float getValue2() {
      return this.value2;
   }

   public float getValue3() {
      return this.value3;
   }

   public float getValue() {
      return this.value;
   }

   public float getValue4() {
      return this.value4;
   }

   public float getValue5() {
      return this.value5;
   }
}
