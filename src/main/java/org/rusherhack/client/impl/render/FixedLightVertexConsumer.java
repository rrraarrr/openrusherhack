package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.vertex.VertexConsumer;

public record FixedLightVertexConsumer(VertexConsumer consumer, int count) implements VertexConsumer {
   @Override
   public VertexConsumer setNormal(float f, float f2, float f3) {
      return this;
   }

   @Override
   public VertexConsumer addVertex(float f, float f2, float f3) {
      if (this.consumer != null) {
         this.consumer.addVertex(f, f2, f3).setColor(this.count);
      }

      return this;
   }

   @Override
   public VertexConsumer setUv1(int n, int n2) {
      return this;
   }

   public int getCount() {
      return this.count;
   }

   @Override
   public VertexConsumer setUv2(int n, int n2) {
      return this;
   }

   @Override
   public VertexConsumer setLineWidth(float f) {
      return this;
   }

   @Override
   public VertexConsumer setColor(int n, int n2, int n3, int n4) {
      return this;
   }

   @Override
   public VertexConsumer setUv(float f, float f2) {
      if (this.consumer != null) {
         this.consumer.setUv(f, f2);
      }

      return this;
   }

   @Override
   public VertexConsumer setColor(int n) {
      return this;
   }

   public VertexConsumer getConsumer() {
      return this.consumer;
   }
}
