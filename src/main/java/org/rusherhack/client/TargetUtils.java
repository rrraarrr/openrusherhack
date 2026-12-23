package org.rusherhack.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.api.Globals;

public final class TargetUtils implements Globals {
   @Deprecated
   public static boolean isUnobstructed(BlockPos pos) {
      VoxelShape shape;
      if ((shape = Blocks.OBSIDIAN.defaultBlockState().getCollisionShape(Globals.mc.level, pos)).isEmpty()) {
         return true;
      } else {
         return Globals.mc.level.isUnobstructed(null, shape.move(pos.getX(), pos.getY(), pos.getZ()));
      }
   }

   @Deprecated
   public static boolean canPlaceBlock(BlockPos pos) {
      if (isSolid(pos)) {
         return false;
      }

      Direction[] directions;
      int n = (directions = Direction.values()).length;

      for (int i = 0; i < n; i++) {
         Direction dir = directions[i];
         BlockPos pos2 = pos.offset(dir.getUnitVec3i());
         if (!Globals.mc.level.isEmptyBlock(pos2) && isUnobstructed(pos2) && Globals.mc.level.getBlockState(pos).canBeReplaced()) {
            return true;
         }
      }

      return false;
   }

   @Deprecated
   public static Player getNearestPlayer(Entity entity) {
      return getNearestPlayer(entity, -1.0F);
   }

   @Deprecated
   public static boolean isSolid(BlockPos pos) {
      if (!Globals.mc.level.getBlockState(pos).canBeReplaced()) {
         return true;
      } else {
         return false;
      }
   }

   @Deprecated
   public static Player getNearestPlayer(Entity entity, float f) {
      return Globals.mc.level.getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), f, a -> {
         Entity entity2 = a;
         if (!entity2.equals(entity)) {
            return true;
         } else {
            return false;
         }
      });
   }

   @Deprecated
   public static List<BlockPos> getBlocksInRadius(BlockPos pos, float f) {
      ArrayList list = new ArrayList();
      int x = pos.getX();
      int z = pos.getZ();

      int n;
      for (int i = x - (int)f; i <= x + f; i++) {
         for (n = z - (int)f; n <= z + f; n++) {
            if ((x - i) * (x - i) + (z - n) * (z - n) < f * f) {
               BlockPos pos2 = new BlockPos(i, pos.getY(), n);
               list.add(pos2);
            }
         }
      }

      return list;
   }
}
