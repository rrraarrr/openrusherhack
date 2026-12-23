package org.rusherhack.client.impl.render;

import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public record MergedBoxFace(Vec3 vec, Vec3 vec2, Direction... direction) {
   public Direction[] getDirection() {
      return this.direction;
   }

   @Override
   public int hashCode() {
      Object[] args = new Object[]{this.vec, null};
      args[1] = this.vec2;
      return Objects.hash(args);
   }

   public Vec3 getVec2() {
      return this.vec2;
   }

   public Vec3 getVec() {
      return this.vec;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (obj instanceof MergedBoxFace mergedBoxFace) {
         if (Objects.equals(this.vec2, mergedBoxFace.vec2) && Objects.equals(this.vec, mergedBoxFace.vec)) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
