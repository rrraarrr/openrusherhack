package org.rusherhack.client.api.utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.world.IMixinClientChunkCache;
import org.rusherhack.client.api.accessors.world.IMixinLevel;

public final class WorldUtils implements Globals {
   public static List<Entity> getEntities() {
      return getEntities(null);
   }

   public static boolean isRaining() {
      if (((IMixinLevel)Globals.mc.level).getRainLevel() > 0.2) {
         return true;
      } else {
         return false;
      }
   }

   public static List<Entity> getEntitiesSorted() {
      return getEntitiesSorted(Globals.mc.getCameraEntity());
   }

   public static List<BlockPos> getCircle(Vec3i vec3i, float f) {
      ArrayList list = new ArrayList();
      int n = Mth.ceil(f);
      int x = vec3i.getX();
      int z = vec3i.getZ();

      int n2;
      for (int i = x - n; i <= x + n; i++) {
         for (n2 = z - n; n2 <= z + n; n2++) {
            int n3 = Mth.square(x - i);
            int n4 = Mth.square(z - n2);
            if (n3 + n4 <= Mth.square(n)) {
               list.add(new BlockPos(i, vec3i.getY(), n2));
            }
         }
      }

      return list;
   }

   public static List<Entity> getEntitiesSorted(Entity entity, Predicate<Entity> predicate) {
      Predicate predicate2 = predicate;
      List<Entity> list;
      (list = getEntities(predicate2)).sort(Comparator.comparingDouble(a -> {
         Entity entity2 = a;
         return entity2.distanceToSqr(entity);
      }));
      return list;
   }

   public static boolean checkCollision(BlockPos pos) {
      return checkCollision(pos, Shapes.block(), null);
   }

   public static List<LevelChunk> getChunks() {
      ArrayList list = new ArrayList();
      if (Globals.mc.level != null) {
         AtomicReferenceArray atomicReferenceArray = ((IMixinClientChunkCache)Globals.mc.level.getChunkSource()).getStorage().chunks;

         for (int i = 0; i < atomicReferenceArray.length(); i++) {
            LevelChunk levelChunk;
            if ((levelChunk = (LevelChunk)atomicReferenceArray.get(i)) != null) {
               list.add(levelChunk);
            }
         }
      }

      return list;
   }

   public static List<Entity> getEntitiesSorted(Entity entity) {
      return getEntitiesSorted(entity, null);
   }

   public static int getMaxY() {
      return Globals.mc.level.getMaxY();
   }

   public static boolean checkCollision(BlockPos pos, VoxelShape shape, Predicate<Entity> predicate) {
      if (shape.isEmpty()) {
         return true;
      }

      VoxelShape shape2 = shape.move(pos.getX(), pos.getY(), pos.getZ());
      Iterator it = Globals.mc.level.getEntities(null, shape2.bounds()).iterator();

      label35:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            Entity entity;
            if ((entity = (Entity)it.next()).isRemoved()) {
               continue label35;
            }

            if (!entity.blocksBuilding) {
               it2 = it;
            } else {
               if (predicate == null || predicate.test(entity)) {
                  if (Shapes.joinIsNotEmpty(shape2, Shapes.create(entity.getBoundingBox()), BooleanOp.AND)) {
                     return false;
                  }
                  continue label35;
               }

               it2 = it;
            }
         }

         return true;
      }
   }

   public static int getMinY() {
      return Globals.mc.level.getMinY();
   }

   public static boolean isThundering() {
      if (Globals.mc.level.dimensionType().hasSkyLight() && !Globals.mc.level.dimensionType().hasCeiling()) {
         if (((IMixinLevel)Globals.mc.level).getThunderLevel() * ((IMixinLevel)Globals.mc.level).getRainLevel() > 0.9) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static List<Entity> getEntities(Predicate<Entity> predicate) {
      Predicate predicate2 = predicate;
      if (Globals.mc.level == null) {
         return new ArrayList<>();
      }

      ArrayList list = new ArrayList();
      Iterator it = ((IMixinLevel)Globals.mc.level).getEntities().getAll().iterator();

      label29:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            Entity entity;
            if ((entity = (Entity)it.next()) != null) {
               if (predicate2 == null || predicate2.test(entity)) {
                  list.add(entity);
               }
               continue label29;
            }
         }

         return list;
      }
   }

   public static List<BlockEntity> getBlockEntities(boolean flag) {
      ArrayList list = new ArrayList();
      Iterator it = getChunks().iterator();

      Iterator it2;
      while (it.hasNext()) {
         for (it2 = ((LevelChunk)it.next()).getBlockEntities().entrySet().iterator(); it2.hasNext(); ) {
            Entry entry = (Entry)it2.next();
            list.add((BlockEntity)entry.getValue());
         }
      }

      if (flag) {
         list.sort(Comparator.comparingDouble(a -> ((BlockEntity)a).getBlockPos().getCenter().distanceTo(Globals.mc.getCameraEntity().position())));
      }

      return list;
   }

   public static List<BlockPos> getSphere(Vec3i vec3i, float f) {
      return getSphere(vec3i, f, null);
   }

   public static BlockPos getBlockPos(Vec3 vec) {
      return new BlockPos(Mth.floor(vec.x), Mth.floor(vec.y), Mth.floor(vec.z));
   }

   public static boolean isReplaceble(BlockPos pos) {
      return Globals.mc.level.getBlockState(pos).canBeReplaced();
   }

   public static List<BlockPos> getSphere(Vec3i vec3i, float f, Predicate<BlockPos> predicate) {
      ArrayList list = new ArrayList();
      int n = Mth.ceil(f);
      int x = vec3i.getX();
      int y = vec3i.getY();
      int z = vec3i.getZ();
      int n2 = Math.max(y - n, getMinY());
      int n3 = Math.min(y + n, getMaxY());
      MutableBlockPos mutableBlockPos = new MutableBlockPos();

      int n4;
      int n5;
      for (n4 = x - n; n4 <= x + n; n4++) {
         int n6;
         for (n5 = z - n; n5 <= z + n; n5++) {
            for (n6 = n2; n6 <= n3; n6++) {
               int n7 = Mth.square(x - n4);
               int n8 = Mth.square(y - n6);
               int n9 = Mth.square(z - n5);
               if (n7 + n8 + n9 <= Mth.square(n)) {
                  mutableBlockPos.set(n4, n6, n5);
                  if (predicate == null || predicate.test(mutableBlockPos)) {
                     list.add(mutableBlockPos.immutable());
                  }
               }
            }
         }
      }

      return list;
   }
}
