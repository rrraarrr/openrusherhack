package org.rusherhack.client.impl.render;

import java.util.ArrayList;
import java.util.HashSet;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BoxCluster {
   private final HashSet<AABB> aABBSet = new HashSet<>();
   private final ArrayList<MergedBoxFace> mergedBoxFaceList;
   private final HashSet<MergedBoxData> mergedBoxDataSet = new HashSet<>();

   public void merge(BoxCluster... boxClusters) {
      int n = boxClusters.length;

      for (int i = 0; i < n; ) {
         BoxCluster boxCluster = boxClusters[i];
         i++;
         this.aABBSet.addAll(boxCluster.aABBSet);
      }

      this.rebuild();
   }

   public void clear() {
      this.mergedBoxDataSet.clear();
      this.aABBSet.clear();
      this.mergedBoxFaceList.clear();
   }

   private void addVisibleFaces(AABB box, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6) {
      double d = box.minX;
      double d2 = box.minY;
      double d3 = box.minZ;
      double d4 = box.maxX;
      double d5 = box.maxY;
      double d6 = box.maxZ;
      if (flag3) {
         this.mergedBoxDataSet
            .add(
               new MergedBoxData(
                  new Vec3(d, d2, d3), new Vec3(d4, d2, d3), new Vec3(d, d5, d3), new Vec3(d4, d5, d3), Direction.NORTH
               )
            );
      }

      if (flag4) {
         this.mergedBoxDataSet
            .add(
               new MergedBoxData(
                  new Vec3(d, d2, d6), new Vec3(d4, d2, d6), new Vec3(d, d5, d6), new Vec3(d4, d5, d6), Direction.SOUTH
               )
            );
      }

      if (flag5) {
         this.mergedBoxDataSet
            .add(
               new MergedBoxData(
                  new Vec3(d, d2, d3), new Vec3(d, d2, d6), new Vec3(d, d5, d3), new Vec3(d, d5, d6), Direction.WEST
               )
            );
      }

      if (flag6) {
         this.mergedBoxDataSet
            .add(
               new MergedBoxData(
                  new Vec3(d4, d2, d3), new Vec3(d4, d2, d6), new Vec3(d4, d5, d3), new Vec3(d4, d5, d6), Direction.EAST
               )
            );
      }

      if (flag2) {
         this.mergedBoxDataSet
            .add(
               new MergedBoxData(
                  new Vec3(d, d2, d3), new Vec3(d4, d2, d3), new Vec3(d, d2, d6), new Vec3(d4, d2, d6), Direction.DOWN
               )
            );
      }

      if (flag) {
         this.mergedBoxDataSet
            .add(
               new MergedBoxData(
                  new Vec3(d, d5, d3), new Vec3(d4, d5, d3), new Vec3(d, d5, d6), new Vec3(d4, d5, d6), Direction.UP
               )
            );
      }
   }

   public Iterable<MergedBoxFace> getMergedBoxFaceList() {
      return this.mergedBoxFaceList;
   }

   public void addBox(AABB box) {
      this.aABBSet.add(box);
   }

   public Iterable<MergedBoxData> getMergedBoxDataSet() {
      return this.mergedBoxDataSet;
   }

   public BoxCluster() {
      this.mergedBoxFaceList = new ArrayList<>();
   }

   public void removeBox(AABB box) {
      this.aABBSet.remove(box);
   }

   public void rebuild() {
      this.aABBSet.forEach(a -> {
         boolean flag = false;
         boolean flag2 = false;
         boolean flag3 = false;
         boolean flag4 = false;
         boolean flag5 = false;
         boolean flag6 = false;
         Direction[] directions;
         int n = (directions = Direction.values()).length;

         for (int i = 0; i < n; i++) {
            Direction dir = directions[i];
            AABB box = a.move(dir.getStepX(), dir.getStepY(), dir.getStepZ());
            if (!this.aABBSet.contains(box)) {
               switch (ChunkMeshRegion.ints[dir.ordinal()]) {
                  case 1:
                     flag = true;
                     break;
                  case 2:
                     flag2 = true;
                     break;
                  case 3:
                     flag3 = true;
                     break;
                  case 4:
                     flag4 = true;
                     break;
                  case 5:
                     flag5 = true;
                     break;
                  case 6:
                     flag6 = true;
               }
            }
         }

         this.addVisibleFaces(a, flag, flag2, flag3, flag4, flag5, flag6);
         this.addVisibleEdges(a, flag, flag2, flag3, flag4, flag5, flag6);
      });
   }

   public void addVisibleEdges(AABB box, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6) {
      double d = box.minX;
      double d2 = box.minY;
      double d3 = box.minZ;
      double d4 = box.maxX;
      double d5 = box.maxY;
      double d6 = box.maxZ;
      if (flag && flag3) {
         ArrayList list = this.mergedBoxFaceList;
         Vec3 vec = new Vec3(d, d5, d3);
         Vec3 vec2 = new Vec3(d4, d5, d3);
         Direction[] directions = new Direction[]{Direction.UP, null};
         directions[1] = Direction.NORTH;
         list.add(new MergedBoxFace(vec, vec2, directions));
      }

      if (flag && flag4) {
         ArrayList list2 = this.mergedBoxFaceList;
         Vec3 vec3 = new Vec3(d, d5, d6);
         Vec3 vec4 = new Vec3(d4, d5, d6);
         Direction[] directions2 = new Direction[]{Direction.UP, null};
         directions2[1] = Direction.SOUTH;
         list2.add(new MergedBoxFace(vec3, vec4, directions2));
      }

      if (flag && flag5) {
         ArrayList list3 = this.mergedBoxFaceList;
         Vec3 vec5 = new Vec3(d, d5, d3);
         Vec3 vec6 = new Vec3(d, d5, d6);
         Direction[] directions3 = new Direction[]{Direction.UP, null};
         directions3[1] = Direction.WEST;
         list3.add(new MergedBoxFace(vec5, vec6, directions3));
      }

      if (flag && flag6) {
         ArrayList list4 = this.mergedBoxFaceList;
         Vec3 vec7 = new Vec3(d4, d5, d3);
         Vec3 vec8 = new Vec3(d4, d5, d6);
         Direction[] directions4 = new Direction[]{Direction.UP, null};
         directions4[1] = Direction.EAST;
         list4.add(new MergedBoxFace(vec7, vec8, directions4));
      }

      if (flag6 && flag3) {
         ArrayList list5 = this.mergedBoxFaceList;
         Vec3 vec9 = new Vec3(d4, d2, d3);
         Vec3 vec10 = new Vec3(d4, d5, d3);
         Direction[] directions5 = new Direction[]{Direction.EAST, null};
         directions5[1] = Direction.NORTH;
         list5.add(new MergedBoxFace(vec9, vec10, directions5));
      }

      if (flag3 && flag5) {
         ArrayList list6 = this.mergedBoxFaceList;
         Vec3 vec11 = new Vec3(d, d2, d3);
         Vec3 vec12 = new Vec3(d, d5, d3);
         Direction[] directions6 = new Direction[]{Direction.NORTH, null};
         directions6[1] = Direction.WEST;
         list6.add(new MergedBoxFace(vec11, vec12, directions6));
      }

      if (flag5 && flag4) {
         ArrayList list7 = this.mergedBoxFaceList;
         Vec3 vec13 = new Vec3(d, d2, d6);
         Vec3 vec14 = new Vec3(d, d5, d6);
         Direction[] directions7 = new Direction[]{Direction.WEST, null};
         directions7[1] = Direction.SOUTH;
         list7.add(new MergedBoxFace(vec13, vec14, directions7));
      }

      if (flag4 && flag6) {
         ArrayList list8 = this.mergedBoxFaceList;
         Vec3 vec15 = new Vec3(d4, d2, d6);
         Vec3 vec16 = new Vec3(d4, d5, d6);
         Direction[] directions8 = new Direction[]{Direction.SOUTH, null};
         directions8[1] = Direction.EAST;
         list8.add(new MergedBoxFace(vec15, vec16, directions8));
      }

      if (flag2 && flag5) {
         ArrayList list9 = this.mergedBoxFaceList;
         Vec3 vec17 = new Vec3(d, d2, d3);
         Vec3 vec18 = new Vec3(d, d2, d6);
         Direction[] directions9 = new Direction[]{Direction.DOWN, null};
         directions9[1] = Direction.WEST;
         list9.add(new MergedBoxFace(vec17, vec18, directions9));
      }

      if (flag2 && flag6) {
         ArrayList list10 = this.mergedBoxFaceList;
         Vec3 vec19 = new Vec3(d4, d2, d3);
         Vec3 vec20 = new Vec3(d4, d2, d6);
         Direction[] directions10 = new Direction[]{Direction.DOWN, null};
         directions10[1] = Direction.EAST;
         list10.add(new MergedBoxFace(vec19, vec20, directions10));
      }

      if (flag2 && flag3) {
         ArrayList list11 = this.mergedBoxFaceList;
         Vec3 vec21 = new Vec3(d, d2, d3);
         Vec3 vec22 = new Vec3(d4, d2, d3);
         Direction[] directions11 = new Direction[]{Direction.DOWN, null};
         directions11[1] = Direction.NORTH;
         list11.add(new MergedBoxFace(vec21, vec22, directions11));
      }

      if (flag2 && flag4) {
         ArrayList list12 = this.mergedBoxFaceList;
         Vec3 vec23 = new Vec3(d, d2, d6);
         Vec3 vec24 = new Vec3(d4, d2, d6);
         Direction[] directions12 = new Direction[]{Direction.DOWN, null};
         directions12[1] = Direction.SOUTH;
         list12.add(new MergedBoxFace(vec23, vec24, directions12));
      }
   }
}
