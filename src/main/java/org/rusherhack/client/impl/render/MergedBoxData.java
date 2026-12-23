package org.rusherhack.client.impl.render;

import java.text.DecimalFormat;
import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public final class MergedBoxData {
   private final Vec3 vec3;
   private final Direction direction;
   private final Vec3 vec32;
   private final Vec3 vec33;
   private final Vec3 vec34;
   private static final DecimalFormat decimalFormat = new DecimalFormat();

   public Vec3[] getCorners() {
      Vec3[] vec3s = new Vec3[]{this.vec32, null, null, null};
      vec3s[1] = this.vec33;
      vec3s[2] = this.vec3;
      vec3s[3] = this.vec34;
      return vec3s;
   }

   public Vec3 getVec33() {
      return this.vec33;
   }

   private boolean cornersEqual(Vec3 vec, Vec3 vec2, Vec3 vec4, Vec3 vec5, Vec3 vec6, Vec3 vec7, Vec3 vec8, Vec3 vec9) {
      if (vec.equals(vec2) && vec4.equals(vec5) && vec6.equals(vec7) && vec8.equals(vec9)) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public String toString() {
      String str = super.toString();
      String str2 = this.vec32.toString();
      String str3 = this.vec33.toString();
      String str4 = this.vec34.toString();
      String str5 = this.vec3.toString();
      return str + "{topLeft=" + str2 + ", topRight=" + str3 + ", bottomLeft=" + str4 + ", bottomRight=" + str5 + "}";
   }

   public Vec3 getVec3() {
      return this.vec3;
   }

   public MergedBoxData(Vec3 vec, Vec3 vec2, Vec3 vec4, Vec3 vec5, Direction dir) {
      this.vec32 = vec;
      this.vec33 = vec2;
      this.vec34 = vec4;
      this.vec3 = vec5;
      this.direction = dir;
   }

   public Direction getDirection() {
      return this.direction;
   }

   @Override
   public int hashCode() {
      Object[] args = new Object[]{this.vec32, null, null, null};
      args[1] = this.vec33;
      args[2] = this.vec3;
      args[3] = this.vec34;
      return Objects.hash(args);
   }

   public Vec3 getVec34() {
      return this.vec34;
   }

   private boolean matchesQuad(MergedBoxData mergedBoxData) {
      if (!this.cornersEqual(this.vec32, mergedBoxData.vec32, this.vec33, mergedBoxData.vec33, this.vec34, mergedBoxData.vec34, this.vec3, mergedBoxData.vec3)
         && !this.cornersEqual(this.vec32, mergedBoxData.vec33, this.vec33, mergedBoxData.vec3, this.vec34, mergedBoxData.vec34, this.vec3, mergedBoxData.vec32)
         && !this.cornersEqual(this.vec32, mergedBoxData.vec34, this.vec33, mergedBoxData.vec3, this.vec34, mergedBoxData.vec32, this.vec3, mergedBoxData.vec33)
         && !this.cornersEqual(this.vec32, mergedBoxData.vec3, this.vec33, mergedBoxData.vec32, this.vec34, mergedBoxData.vec33, this.vec3, mergedBoxData.vec34)) {
         return false;
      }

      return true;
   }

   public Vec3 getVec32() {
      return this.vec32;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         MergedBoxData mergedBoxData = (MergedBoxData)obj;
         return this.matchesQuad(mergedBoxData);
      } else {
         return false;
      }
   }
}
