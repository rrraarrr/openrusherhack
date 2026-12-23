package org.rusherhack.client.impl.util;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.core.serialize.TextSerializable;

public record BreadCrumbPoint(ResourceKey<Level> B, Vec3 vec) implements TextSerializable {

   public ResourceKey<Level> getDimension() {
      return this.B;
   }

   public String toText() {
      String str;
      if (this.B.equals(Level.END)) {
         str = "end";
      } else if (this.B.equals(Level.NETHER)) {
         str = "nether";
      } else {
         str = "overworld";
      }

      Object[] args = new Object[]{str, null, null, null};
      args[1] = this.vec.x();
      args[2] = this.vec.y();
      args[3] = this.vec.z();
      return String.format("%s:%s:%s:%s", args);
   }

   public boolean fromText(String str) {
      return false;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (obj instanceof BreadCrumbPoint) {
         BreadCrumbPoint breadCrumbPoint;
         if ((breadCrumbPoint = (BreadCrumbPoint)obj).B.equals(this.B) && breadCrumbPoint.vec.equals(this.vec)) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public Vec3 getVec() {
      return this.vec;
   }
   public boolean deserialize(java.lang.String _a0) { return this.fromText(_a0); }
   public java.lang.String serialize() { return this.toText(); }
}
