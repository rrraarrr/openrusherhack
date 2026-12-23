package org.rusherhack.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinEntity;

public final class MotionPredictor implements Globals {
   public static Vec3 predictPosition(Vec3 vec, Vec3 vec2, LivingEntity living, int n) {
      LivingEntity living2 = null;
      if (n >= 1 && !(vec2.lengthSqr() < 1.0E-5)) {
         double d;
         boolean flag = (d = vec2.x * vec2.x + vec2.z * vec2.z) > 0.001;

         boolean flag2 = flag;
         double d2 = 0.0;
         double d3 = 0.0;
         if (flag2) {
            double d4 = Math.sqrt(d);
            d2 = vec2.x / d4;
            d3 = vec2.z / d4;
         }

         AABB box;
         AABB box2 = (box = living.getBoundingBox()).move(vec.subtract(living.position()));
         Vec3 vec3 = vec;
         Vec3 vec4 = vec2;

         label113: {
            try {
               int n2 = 0;

               while (n2 < n) {
                  if (vec4.lengthSqr() < 1.0E-5) {
                     living2 = living;
                     break label113;
                  }

                  living.setBoundingBox(box2);
                  Vec3 vec5 = ((IMixinEntity)living).callCollide(vec4);
                  vec3 = vec3.add(vec5);
                  box2 = box2.move(vec5);
                  if (vec5.y != vec4.y && vec4.y < 0.0) {
                     flag = true;
                  } else {
                     flag = false;
                  }

                  boolean flag3 = flag;
                  BlockPos pos;
                  BlockPos pos2 = pos = BlockPos.containing(vec3.x, box2.minY, vec3.z);
                  double d5 = vec5.x;
                  double d6 = vec5.y;
                  double d7 = vec5.z;
                  double d8;
                  double d9;
                  double d10;
                  double d11;
                  if (ExplosionDamageHelper.getBlockState(pos2).is(Blocks.COBWEB)) {
                     d5 *= 0.25;
                     double d12 = d6 * 0.05;
                     d7 *= 0.25;
                     d9 = 1.0;
                     d10 = 0.0;
                     d8 = 1.0;
                     d11 = d12;
                  } else if (!Globals.mc.level.getFluidState(pos).isEmpty()) {
                     d8 = 0.8;
                     d9 = 0.8;
                     d10 = 0.02;
                     d11 = d6;
                  } else {
                     d9 = 0.98;
                     d10 = 0.08;
                     if (flag3) {
                        d8 = ExplosionDamageHelper.getBlockState(BlockPos.containing(vec3.x, box2.minY - 0.1, vec3.z)).getBlock().getFriction() * 0.91;
                        d11 = d6;
                     } else {
                        d8 = 0.91;
                        d11 = d6;
                     }
                  }

                  double d13 = (d11 - d10) * d9;
                  double d14 = d5 * d8;
                  double d15 = d7 * d8;
                  if (flag2) {
                     double d16 = flag3 ? 0.1 : 0.02;
                     d14 += d2 * d16;
                     d15 += d3 * d16;
                     double d17 = flag3 ? 0.28 : 0.25;
                     double d18;
                     if ((d18 = Math.sqrt(d14 * d14 + d15 * d15)) > d17) {
                        d14 = d14 / d18 * d17;
                        d15 = d15 / d18 * d17;
                     }
                  }

                  n2++;
                  vec4 = new Vec3(d14, d13, d15);
               }
            } catch (Throwable e) {
               living.setBoundingBox(box);
               throw e;
            }

            living2 = living;
         }

         living2.setBoundingBox(box);
         return vec3;
      } else {
         return vec;
      }
   }

   public static Vec3 predictEntityPosition(Vec3 vec, LivingEntity living, int n) {
      return predictPosition(vec, living.getDeltaMovement(), living, n);
   }

   public static Vec3 predictEntity(LivingEntity living, int n) {
      return predictEntityPosition(living.position(), living, n);
   }
}
