package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.buffers.Std140Builder;
import java.nio.ByteBuffer;
import net.minecraft.client.renderer.DynamicUniformStorage.DynamicUniform;

public record ChamsUniformData(
   float value, float value2, boolean flag, float value3, int count, boolean flag2, int count2, boolean flag3, boolean flag4, float value4, float value5
) implements DynamicUniform {
   public float getValue3() {
      return this.value3;
   }

   public float getValue4() {
      return this.value4;
   }

   public int getCount() {
      return this.count;
   }

   @Override
   public void write(ByteBuffer byteBuffer) {
      Std140Builder std140Builder = Std140Builder.intoBuffer(byteBuffer).putVec2(this.value, this.value2);
      byte b;
      if (this.flag) {
         b = 1;
      } else {
         b = 0;
      }

      std140Builder = std140Builder.putInt(b).putFloat(this.value3).putInt(this.count);
      if (this.flag2) {
         b = 1;
      } else {
         b = 0;
      }

      std140Builder = std140Builder.putInt(b).putInt(this.count2);
      if (this.flag3) {
         b = 1;
      } else {
         b = 0;
      }

      std140Builder = std140Builder.putInt(b);
      if (this.flag4) {
         b = 1;
      } else {
         b = 0;
      }

      std140Builder.putInt(b).putFloat(this.value4).putFloat(this.value5);
   }

   public float getValue2() {
      return this.value2;
   }

   public float getValue() {
      return this.value;
   }

   public boolean isFlag2() {
      return this.flag2;
   }

   public boolean isFlag3() {
      return this.flag3;
   }

   public boolean isFlag4() {
      return this.flag4;
   }

   public float getValue5() {
      return this.value5;
   }

   public boolean isFlag() {
      return this.flag;
   }

   public int getCount2() {
      return this.count2;
   }
}
