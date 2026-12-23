package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.util.enums.EspChunkRenderMode;
import org.rusherhack.client.impl.module.render.ESP;

import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.shapes.Shapes;
import org.rusherhack.client.ExplosionDamageHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.system.IChunkProcessor$Processee;
import org.rusherhack.client.impl.render.BoxCluster;
import org.rusherhack.core.utils.Pair;

public final class EspChunkProcessor implements IChunkProcessor$Processee {
   public EspChunkProcessor() {
   }

   private Pair<BlockPos, BlockPos> findTunnelPair(BlockPos pos) {
      if (!Globals.mc.level.getBlockState(pos).getCollisionShape(Globals.mc.level, pos).isEmpty()) {
         return null;
      }

      BlockPos pos2 = pos.above();
      BlockPos pos3 = pos.below();
      BlockState state = Globals.mc.level.getBlockState(pos2);
      BlockState state2 = Globals.mc.level.getBlockState(pos3);
      boolean flag = state.getCollisionShape(Globals.mc.level, pos2).isEmpty();
      boolean flag2 = state2.getCollisionShape(Globals.mc.level, pos3).isEmpty();
      if (!flag && !flag2) {
         return null;
      }

      boolean flag3 = flag2 && flag;

      BlockPos pos4;
      BlockPos pos5;
      if (flag3) {
         pos5 = pos2;
         pos4 = pos3;
      } else {
         pos5 = flag ? pos2 : pos;
         pos4 = flag2 ? pos3 : pos;
      }

      return !Globals.mc.level.getBlockState(pos5.above()).getCollisionShape(Globals.mc.level, pos5.above()).isEmpty()
            && !Globals.mc.level.getBlockState(pos4.below()).getCollisionShape(Globals.mc.level, pos4.below()).isEmpty()
         ? new Pair<>(pos5, pos4)
         : null;
   }

   private int countSolidSides(BlockPos pos, BlockPos pos2) {
      int n = 0;
      if (!Globals.mc.level.getBlockState(pos.north()).getCollisionShape(Globals.mc.level, pos.north()).isEmpty()
         && !Globals.mc.level.getBlockState(pos2.north()).getCollisionShape(Globals.mc.level, pos2.north()).isEmpty()) {
         n++;
      }

      if (!Globals.mc.level.getBlockState(pos.east()).getCollisionShape(Globals.mc.level, pos.east()).isEmpty()
         && !Globals.mc.level.getBlockState(pos2.east()).getCollisionShape(Globals.mc.level, pos2.east()).isEmpty()) {
         n++;
      }

      if (!Globals.mc.level.getBlockState(pos.south()).getCollisionShape(Globals.mc.level, pos.south()).isEmpty()
         && !Globals.mc.level.getBlockState(pos2.south()).getCollisionShape(Globals.mc.level, pos2.south()).isEmpty()) {
         n++;
      }

      if (!Globals.mc.level.getBlockState(pos.west()).getCollisionShape(Globals.mc.level, pos.west()).isEmpty()
         && !Globals.mc.level.getBlockState(pos2.west()).getCollisionShape(Globals.mc.level, pos2.west()).isEmpty()) {
         n++;
      }

      return n;
   }

   @Override
   public void process(ChunkPos chunkPos, boolean flag) {
      LevelChunk levelChunk;
      if (!(levelChunk = Globals.mc.level.getChunk(chunkPos.x, chunkPos.z)).isEmpty()) {
         ArrayList list = new ArrayList();
         ArrayList list2 = new ArrayList();
         int n = levelChunk.getMinY();

         int n2;
         for (int i = n2 = 0; i < levelChunk.getSections().length; i = ++n2) {
            LevelChunkSection levelChunkSection;
            if ((levelChunkSection = levelChunk.getSections()[n2]) != null && !levelChunkSection.hasOnlyAir()) {
               int n3 = n + n2 * 16;

               int n4;
               int n5;
               for (i = n4 = 0; i < 16; i = ++n4) {
                  for (i = n5 = 0; i < 16; i = ++n5) {
                     ArrayList list3 = new ArrayList();

                     for (byte j = 0; j < 16; ) {
                        BlockPos pos = new BlockPos(chunkPos.x * 16 + n4, n3 + j, chunkPos.z * 16 + n5);
                        if ((Boolean)ESP.INSTANCE.vertical.getValue()
                           && Globals.mc.level.getBlockState(pos).getCollisionShape(Globals.mc.level, pos).isEmpty()
                           && Globals.mc.level.getBlockState(pos.above()).getCollisionShape(Globals.mc.level, pos.above()).isEmpty()
                           && this.countSolidSides(pos.above(), pos) == 4) {
                           list3.add(pos);
                        }

                        Pair pair;
                        if ((pair = this.findNearbyTunnelPair(pos)) != null) {
                           BlockPos pos2 = (BlockPos)pair.getA();
                           BlockPos pos3 = (BlockPos)pair.getB();
                           i = Math.abs(pos2.getY() - pos3.getY());
                           if (i > 1) {
                           } else {
                           }

                           if (this.countSolidSides(pos2, pos3) == 2) {
                              int n6 = 0;
                              BlockPos[] positions;
                              int n7 = (positions = ExplosionDamageHelper.getCrystalOffsets(pos3, false)).length;

                              for (int k = 0; k < n7; k++) {
                                 BlockPos pos4 = positions[k];
                                 Pair pair2;
                                 if ((pair2 = this.findNearbyTunnelPair(pos4)) != null) {
                                    BlockPos pos5 = (BlockPos)pair2.getA();
                                    BlockPos pos6 = (BlockPos)pair2.getB();
                                    if (this.countSolidSides(pos5, pos6) == 2) {
                                       n6++;
                                    }
                                 }
                              }

                              if (n6 >= 2) {
                                 list.add(pos3);
                              }
                           }
                        }

                        j += 2;
                     }

                     if (list3.size() >= ESP.INSTANCE.minHeight.getValue() / 2) {
                        list2.addAll(list3);
                     }
                  }
               }
            }
         }

         int n8;
         int n9 = (n8 = ESP.INSTANCE.strictness.getValue()) / 2;
         ArrayList list4 = new ArrayList();

         for (BlockPos pos7 : (Iterable<BlockPos>)list) {
            int n10 = 0;
            Iterator it = list.iterator();

            label101:
            while (true) {
               Iterator it2 = it;

               while (it2.hasNext()) {
                  BlockPos pos8 = (BlockPos)it.next();
                  if (pos7.equals(pos8)) {
                     it2 = it;
                  } else if (list4.contains(pos8)) {
                     it2 = it;
                  } else {
                     if (Math.abs(pos8.getY() - pos7.getY()) <= n8) {
                        if (new BlockPos(pos8.getX(), pos7.getY(), pos8.getZ()).distManhattan(pos7) <= n8) {
                           n10++;
                        }
                        continue label101;
                     }

                     it2 = it;
                  }
               }

               if (n10 < n8) {
                  list4.add(pos7);
               }
               break;
            }
         }

         list.removeAll(list4);
         list.addAll(list2);
         ESP.INSTANCE.tunnelNeedsRefresh = true;
         ESP.INSTANCE.blockPosList.removeIf(a -> {
            BlockPos pos9 = a;
            if (SectionPos.blockToSectionCoord(pos9.getX()) == chunkPos.x && SectionPos.blockToSectionCoord(pos9.getZ()) == chunkPos.z) {
               return true;
            } else {
               return false;
            }
         });
         ESP.INSTANCE.blockPosList.addAll(list);
         if (ESP.INSTANCE.render.getValue().equals(EspChunkRenderMode.QUADS)) {
            BoxCluster boxCluster = new BoxCluster();
            Iterator it3 = list.iterator();

            while (it3.hasNext()) {
               BlockPos pos10 = (BlockPos)it3.next();
               boxCluster.addBox(Shapes.box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0).bounds().move(pos10));
               boxCluster.addBox(Shapes.box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0).bounds().move(pos10.above()));
            }

            boxCluster.rebuild();
            ESP.INSTANCE.chunkPosMap.put(chunkPos, boxCluster);
         }
      }
   }

   private Pair<BlockPos, BlockPos> findNearbyTunnelPair(BlockPos pos) {
      Pair pair;
      if ((pair = this.findTunnelPair(pos)) != null) {
         return pair;
      }

      Pair pair2;
      if ((pair2 = this.findTunnelPair(pos.above())) != null) {
         return pair2;
      }

      Pair pair3;
      if ((pair3 = this.findTunnelPair(pos.below())) != null) {
         return pair3;
      }

      Pair pair4;
      return (pair4 = this.findTunnelPair(pos.above(2))) != null ? pair4 : this.findTunnelPair(pos.below(2));
   }

   @Override
   public boolean isActive() {
      if (ESP.INSTANCE != null && ESP.INSTANCE.isToggled() && (Boolean)ESP.INSTANCE.tunnels.getValue()) {
         return true;
      } else {
         return false;
      }
   }
}