package org.rusherhack.client.api.utils;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.core.utils.MathUtils;

public final class EntityUtils implements Globals {

   public static String getNameForEntity(Entity entity) {
      if (entity instanceof ItemEntity itemEntity) {
         String name = entity.getName().getString();
         int n;
         int n2 = n = itemEntity.getItem().getCount();
         if (n2 > 1) {
            name = name + " x" + n;
         }

         return name;
      } else {
         return entity.getName().getString();
      }
   }

   public static Vec3 interpolateEntityVec(Entity entity, float f) {
      double[] doubles = interpolateEntityPosition(entity, f);
      double d = doubles[0];
      return new Vec3(d, doubles[1], doubles[2]);
   }

   public static double[] interpolateEntityPosition(Entity entity, float f) {
      if (entity.tickCount == 0) {
         double[] doubles = new double[]{entity.getX(), 0.0, 0.0};
         doubles[1] = entity.getY();
         doubles[2] = entity.getZ();
         return doubles;
      } else {
         double d = MathUtils.interpolate(entity.getX(), entity.xo, f);
         double d2 = MathUtils.interpolate(entity.getY(), entity.yo, f);
         double d3 = MathUtils.interpolate(entity.getZ(), entity.zo, f);
         double[] doubles2 = new double[]{d, 0.0, 0.0};
         doubles2[1] = d2;
         doubles2[2] = d3;
         return doubles2;
      }
   }
}
