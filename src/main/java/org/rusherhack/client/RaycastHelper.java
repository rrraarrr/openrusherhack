package org.rusherhack.client;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinEntity;
import org.rusherhack.client.api.accessors.world.IMixinClipContext;
import org.rusherhack.client.api.utils.RotationUtils;

public final class RaycastHelper implements Globals {
   private static final Int2ObjectMap<Vec3[]> POINT_GRID_CACHE = new Int2ObjectOpenHashMap();

   public static Vec3 getClosestPointOnEntity(Entity entity, boolean flag) {
      AABB box;
      Vec3 vec = (box = entity.getBoundingBox()).getCenter();
      Vec3 vec2 = clampToAABB(Globals.mc.player.getEyePosition(), box);
      Vec3 vec3 = Globals.mc.player.getEyePosition();
      CollisionContext collisionContext = CollisionContext.of(Globals.mc.player);
      Vec3[] vec3s = getSamplePoints(box, 2.0);
      Vec3 vec4 = vec;
      if (vec3s.length == 0) {
         return vec4;
      }

      vec3s[0] = vec2.subtract(box.getMinPosition());
      int n = vec3s.length;

      for (int i = 0; i < n; i++) {
         Vec3 vec5;
         Vec3 vec6 = (vec5 = vec3s[i]).add(box.getMinPosition());
         if (!(vec3.distanceToSqr(vec6) > vec3.distanceToSqr(vec4))
            && (!flag || vec4.equals(vec) || raycast(vec3, vec6, Block.OUTLINE, Fluid.NONE, collisionContext).getType() != Type.BLOCK)) {
            if (vec6.equals(vec2)) {
               return vec6;
            }

            vec4 = vec6;
         }
      }

      return vec4;
   }

   public static BlockHitResult clip(ClipContext clipContext) {
      IMixinClipContext clipContext2 = (IMixinClipContext)clipContext;
      return raycast(clipContext.getFrom(), clipContext.getTo(), clipContext2.getBlock(), clipContext2.getFluid(), clipContext2.getCollisionContext());
   }

   public static BlockHitResult clipFiltered(ClipContext clipContext, Predicate<BlockPos> predicate) {
      IMixinClipContext clipContext2 = (IMixinClipContext)clipContext;
      return BlockGetter.traverseBlocks(clipContext.getFrom(), clipContext.getTo(), clipContext, (a, b) -> {
         Predicate predicate2 = predicate;
         if (predicate2 != null && !predicate2.test(b)) {
            return null;
         }

         BlockState state;
         if ((state = ExplosionDamageHelper.getBlockState(b)).isAir()) {
            if (predicate2 == null) {
               return null;
            }

            state = Blocks.BEDROCK.defaultBlockState();
         }

         return clipBlock(a.getFrom(), a.getTo(), b, state, clipContext2.getBlock(), clipContext2.getFluid(), ((IMixinClipContext)clipContext).getCollisionContext());
      }, a2 -> miss(a2.getFrom(), a2.getTo()));
   }

   public static BlockHitResult clipBlock(Vec3 vec, Vec3 vec2, BlockPos pos, BlockState state, Block block, Fluid fluid, CollisionContext collisionContext) {
      BlockHitResult hit;
      BlockHitResult hit2;
      if ((hit2 = block.get(state, Globals.mc.level, pos, collisionContext).clip(vec, vec2, pos)) != null
         && block != Block.COLLIDER
         && (hit = state.getInteractionShape(Globals.mc.level, pos).clip(vec, vec2, pos)) != null) {
         double d = vec.distanceToSqr(hit2.getLocation());
         if (vec.distanceToSqr(hit.getLocation()) < d) {
            hit2 = hit2.withDirection(hit.getDirection());
         }
      }

      if (fluid == Fluid.NONE) {
         return hit2;
      }

      FluidState fluidState = state.getFluidState();
      if (!fluid.canPick(fluidState)) {
         return hit2;
      }

      VoxelShape shape;
      if ((shape = fluidState.getShape(Globals.mc.level, pos)) == Shapes.empty()) {
         return hit2;
      }

      BlockHitResult hit3 = shape.clip(vec, vec2, pos);
      double d2 = hit2 == null ? Double.MAX_VALUE : vec.distanceToSqr(hit2.getLocation());
      double d3 = hit3 == null ? Double.MAX_VALUE : vec.distanceToSqr(hit3.getLocation());
      return d2 <= d3 ? hit2 : hit3;
   }

   public static boolean isFaceVisible(BlockPos pos, Direction dir) {
      VoxelShape shape;
      AABB box = (shape = ExplosionDamageHelper.getBlockState(pos).getShape(Globals.mc.level, pos)).isEmpty()
         ? new AABB(pos)
         : shape.move(pos.getX(), pos.getY(), pos.getZ()).bounds();
      Vec3 vec = Globals.mc.player.position();
      AABB box2;
      if ((box2 = new AABB(vec.x, vec.y + 0.4, vec.z, vec.x, vec.y + 1.62, vec.z)).intersects(box)) {
         return true;
      }

      switch (DirectionSwitchMap.ints[dir.ordinal()]) {
         case 1:
            if (box2.minY > box.minY) {
               return false;
            }
            break;
         case 2:
            if (box2.maxY < box.maxY) {
               return false;
            }
            break;
         case 3:
            if (box2.minZ > box.minZ) {
               return false;
            }
            break;
         case 4:
            if (box2.maxZ < box.maxZ) {
               return false;
            }
            break;
         case 5:
            if (box2.minX > box.minX) {
               return false;
            }
            break;
         case 6:
            if (box2.maxX < box.maxX) {
               return false;
            }
            break;
         default:
            throw new MatchException(null, null);
      }

      return true;
   }

   private static Vec3 clampToAABB(Vec3 vec, AABB box) {
      float f = Mth.clamp((float)vec.x, (float)box.minX, (float)box.maxX);
      float f2 = Mth.clamp((float)vec.y, (float)box.minY, (float)box.maxY);
      float f3 = Mth.clamp((float)vec.z, (float)box.minZ, (float)box.maxZ);
      return new Vec3(f, f2, f3);
   }

   public static float getDistanceToBlock(BlockPos pos) {
      VoxelShape shape;
      AABB box;
      BlockPos pos2;
      if ((shape = ExplosionDamageHelper.getBlockState(pos).getShape(Globals.mc.level, pos)).isEmpty()) {
         box = Shapes.block().bounds();
         pos2 = pos;
      } else {
         box = shape.bounds();
         pos2 = pos;
      }

      return getDistanceToAABB(box.move(pos2));
   }

   private static boolean isAimingAtBox(AABB box, float f, float f2) {
      Vec3 vec = Globals.mc.player.getEyePosition();
      if (box.contains(vec)) {
         return true;
      } else {
         Vec3 vec2 = vec.add(Vec3.directionFromRotation(f2, f).scale(vec.distanceTo(box.getCenter())));
         return box.clip(vec, vec2).isPresent();
      }
   }

   public static Vec3 getHitVec(BlockPos pos, @Nullable Direction dir, boolean flag) {
      VoxelShape shape;
      AABB box = (shape = ExplosionDamageHelper.getBlockState(pos).getShape(Globals.mc.level, pos)).isEmpty() ? Shapes.block().bounds() : shape.bounds();
      Vec3 vec = box.move(pos).getCenter();
      if (dir == null) {
         return vec;
      }

      Vec3 vec2 = dir.getUnitVec3();
      double d = shape.max(dir.getAxis()) / 2.0;
      Vec3 vec3 = vec.add(vec2.x * d, vec2.y * d, vec2.z * d);
      if (!flag) {
         return vec3;
      }

      Vec3 vec4 = Globals.mc.player.getEyePosition();
      Vec3 vec5 = vec3;
      BlockHitResult hit;
      double d2 = (hit = raycast(vec4, vec5, Block.OUTLINE, Fluid.NONE, Globals.mc.player)).getType().equals(Type.BLOCK)
            && hit.getBlockPos().equals(pos)
            && hit.getDirection().equals(dir)
         ? vec4.distanceToSqr(vec5)
         : Double.MAX_VALUE;
      Direction[] directions;
      int n = (directions = Direction.values()).length;

      for (int i = 0; i < n; i++) {
         Direction dir2;
         if (!(dir2 = directions[i]).getAxis().equals(dir.getAxis())) {
            Vec3 vec6 = dir2.getUnitVec3();
            double d3 = box.max(dir2.getAxis()) / 3.0;
            Vec3 vec7;
            Vec3 vec8 = vec7 = vec3.add(vec6.x * d3, vec6.y * d3, vec6.z * d3);
            double d4 = vec4.distanceToSqr(vec7);
            BlockHitResult hit2;
            if ((
                  !(hit2 = raycast(vec4, vec8, Block.OUTLINE, Fluid.NONE, Globals.mc.player)).getType().equals(Type.BLOCK)
                     || hit2.getBlockPos().equals(pos) && hit2.getDirection().equals(dir)
               )
               && d4 < d2) {
               vec5 = vec7;
               d2 = d4;
            }
         }
      }

      return vec5;
   }

   public static BlockHitResult raycast(Vec3 vec, Vec3 vec2, Block block, Fluid fluid, Entity entity) {
      return raycast(vec, vec2, block, fluid, CollisionContext.of(entity));
   }

   public static BlockHitResult raycast(Vec3 vec, Vec3 vec2, Block block, Fluid fluid, CollisionContext collisionContext) {
      if (vec.equals(vec2)) {
         return miss(vec, vec2);
      }

      double d = Mth.lerp(-1.0E-7, vec2.x, vec.x);
      double d2 = Mth.lerp(-1.0E-7, vec2.y, vec.y);
      double d3 = Mth.lerp(-1.0E-7, vec2.z, vec.z);
      double d4 = Mth.lerp(-1.0E-7, vec.x, vec2.x);
      double d5 = Mth.lerp(-1.0E-7, vec.y, vec2.y);
      double d6 = Mth.lerp(-1.0E-7, vec.z, vec2.z);
      int n = Mth.floor(d4);
      int n2 = Mth.floor(d5);
      int n3 = Mth.floor(d6);
      MutableBlockPos mutableBlockPos = new MutableBlockPos(n, n2, n3);
      LevelChunk levelChunk;
      if ((levelChunk = (LevelChunk)Globals.mc.level.getChunk(mutableBlockPos.getX() >> 4, mutableBlockPos.getZ() >> 4, ChunkStatus.FULL, false)) == null) {
         return miss(vec, vec2);
      }

      BlockHitResult hit;
      if ((hit = clipBlock(vec, vec2, mutableBlockPos, levelChunk.getBlockState(mutableBlockPos), block, fluid, collisionContext)) != null) {
         return hit;
      }

      double d7 = d - d4;
      double d8 = d2 - d5;
      double d9 = d3 - d6;
      int n4 = Mth.sign(d7);
      int n5 = Mth.sign(d8);
      int n6 = Mth.sign(d9);
      double d10 = n4 == 0 ? Double.MAX_VALUE : n4 / d7;
      double d11 = n5 == 0 ? Double.MAX_VALUE : n5 / d8;
      double d12 = n6 == 0 ? Double.MAX_VALUE : n6 / d9;
      double d13 = d10 * (n4 > 0 ? 1.0 - Mth.frac(d4) : Mth.frac(d4));
      double d14 = d11 * (n5 > 0 ? 1.0 - Mth.frac(d5) : Mth.frac(d5));
      double d15 = d12 * (n6 > 0 ? 1.0 - Mth.frac(d6) : Mth.frac(d6));

      BlockHitResult hit2;
      label89:
      while (true) {
         for (double d16 = d13; d16 <= 1.0 || d14 <= 1.0 || d15 <= 1.0; d16 = d13) {
            MutableBlockPos mutableBlockPos2;
            if (d13 < d14) {
               if (d13 < d15) {
                  n += n4;
                  d13 += d10;
                  mutableBlockPos2 = mutableBlockPos;
               } else {
                  n3 += n6;
                  d15 += d12;
                  mutableBlockPos2 = mutableBlockPos;
               }
            } else if (d14 < d15) {
               n2 += n5;
               d14 += d11;
               mutableBlockPos2 = mutableBlockPos;
            } else {
               n3 += n6;
               d15 += d12;
               mutableBlockPos2 = mutableBlockPos;
            }

            mutableBlockPos2.set(n, n2, n3);
            int n7 = n >> 4;
            int n8 = n3 >> 4;
            if ((levelChunk.getPos().x != n7 || levelChunk.getPos().z != n8)
               && (levelChunk = (LevelChunk)Globals.mc.level.getChunk(n7, n8, ChunkStatus.FULL, false)) == null) {
               return miss(vec, vec2);
            }

            BlockState state;
            if (!(state = levelChunk.getBlockState(mutableBlockPos)).isAir()) {
               if ((hit2 = clipBlock(vec, vec2, mutableBlockPos, state, block, fluid, collisionContext)) != null) {
                  break label89;
               }
               continue label89;
            }
         }

         return miss(vec, vec2);
      }

      return hit2;
   }

   private static int gridCacheKey(AABB box, double d) {
      int n = Double.hashCode(box.getXsize());
      int n2 = 31 * n + Double.hashCode(box.getYsize());
      int n3 = 31 * n2 + Double.hashCode(box.getZsize());
      return 31 * n3 + Double.hashCode(d);
   }

   @Deprecated
   public static boolean isObstructed(Vec3 vec) {
      if (clip(new ClipContext(Globals.mc.player.getEyePosition(), vec, Block.OUTLINE, Fluid.NONE, Globals.mc.player)).getType() != Type.MISS) {
         return true;
      } else {
         return false;
      }
   }

   @Deprecated
   public static boolean isBlockObstructed(BlockPos pos) {
      float f = getDistanceToBlock(pos) + 1.74F;
      Vec3 vec = Globals.mc.player.getEyePosition();
      float[] floats = RotationUtils.getRotations(Vec3.atCenterOf(pos));
      IMixinEntity entity = (IMixinEntity)Globals.mc.player;
      Vec3 vec2 = vec.add(entity.invokeCalculateViewVector(floats[1], floats[0]).scale(f));
      BlockHitResult hit;
      if ((hit = clip(new ClipContext(vec, vec2, Block.OUTLINE, Fluid.NONE, Globals.mc.player))).getType() != Type.MISS && pos.equals(hit.getBlockPos())) {
         return false;
      }

      return true;
   }

   public static Vec3 getFaceCenter(BlockPos pos, @Nullable Direction dir) {
      VoxelShape shape;
      AABB box;
      BlockPos pos2;
      if ((shape = ExplosionDamageHelper.getBlockState(pos).getShape(Globals.mc.level, pos)).isEmpty()) {
         box = Shapes.block().bounds();
         pos2 = pos;
      } else {
         box = shape.bounds();
         pos2 = pos;
      }

      Vec3 vec = box.move(pos2).getCenter();
      if (dir == null) {
         return vec;
      }

      Vec3 vec2 = dir.getUnitVec3();
      double d = shape.max(dir.getAxis()) / 2.0;
      return vec.add(vec2.x * d, vec2.y * d, vec2.z * d);
   }

   private static BlockHitResult miss(Vec3 vec, Vec3 vec2) {
      return BlockHitResult.miss(vec2, Direction.getApproximateNearest(vec.subtract(vec2)), BlockPos.containing(vec2));
   }

   private static float getDistanceToAABB(AABB box) {
      Vec3 vec = Globals.mc.player.getEyePosition();
      return (float)vec.distanceTo(clampToAABB(vec, box));
   }

   public static Vec3[] getSamplePoints(AABB box, double d) {
      AABB box2;
      double d2 = 1.0 / (((box2 = box.move(-box.minX, -box.minY, -box.minZ)).maxX - box2.minX) * d + 1.0);
      double d3 = 1.0 / ((box2.maxY - box2.minY) * d + 1.0);
      double d4 = 1.0 / ((box2.maxZ - box2.minZ) * d + 1.0);
      if (!(d2 < 0.0) && !(d3 < 0.0) && !(d4 < 0.0)) {
         int n = gridCacheKey(box2, d);
         Vec3[] vec3s;
         if ((vec3s = (Vec3[])POINT_GRID_CACHE.get(n)) != null) {
            return vec3s;
         }

         double d5 = (1.0 - Math.floor(1.0 / d2) * d2) / 2.0;
         double d6 = (1.0 - Math.floor(1.0 / d3) * d3) / 2.0;
         double d7 = (1.0 - Math.floor(1.0 / d4) * d4) / 2.0;
         ArrayList list = new ArrayList();

         for (double d8 = 0.0; d8 <= 1.0; d8 += d2) {
            double d9 = Mth.lerp(d8 + d5, box2.minX, box2.maxX);

            for (double d10 = 0.0; d10 <= 1.0; d10 += d3) {
               double d11 = Mth.lerp(d10 + d6, box2.minY, box2.maxY);

               for (double d12 = 0.0; d12 <= 1.0; ) {
                  double d13 = Mth.lerp(d12 + d7, box2.minZ, box2.maxZ);
                  list.add(new Vec3(d9, d11, d13));
                  d12 += d4;
               }
            }
         }

         Vec3 vec = box2.getCenter();
         list.sort(Comparator.comparingDouble(a -> {
            Vec3 vec2 = (Vec3)a;
            return vec2.distanceToSqr(vec);
         }));
         Vec3[] vec3s2 = (Vec3[])list.toArray(new Vec3[0]);
         POINT_GRID_CACHE.put(n, vec3s2);
         return vec3s2;
      } else {
         return new Vec3[0];
      }
   }

   public static boolean isAimingAtEntity(Entity entity, float f, float f2) {
      return isAimingAtBox(entity.getBoundingBox(), f, f2);
   }

   public static float getDistanceToEntity(Entity entity) {
      return getDistanceToAABB(entity.getBoundingBox());
   }

   public static boolean isAimingAtBlock(BlockPos pos, float f, float f2) {
      BlockState state;
      if ((state = ExplosionDamageHelper.getBlockState(pos)).isAir()) {
         state = Blocks.BEDROCK.defaultBlockState();
      }

      Vec3 vec = Globals.mc.player.getEyePosition();
      if (clipBlock(
            vec,
            vec.add(Vec3.directionFromRotation(f2, f).scale(vec.distanceTo(Vec3.atCenterOf(pos)))),
            pos,
            state,
            Block.OUTLINE,
            Fluid.SOURCE_ONLY,
            CollisionContext.of(Globals.mc.player)
         )
         != null) {
         return true;
      } else {
         return false;
      }
   }
}