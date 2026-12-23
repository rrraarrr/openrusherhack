package org.rusherhack.client;

import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectArrayMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinEntity;
import org.rusherhack.client.api.accessors.world.IMixinDamageSources;

public final class ExplosionDamageHelper implements Globals {
   private static final DamageSource damageSource = ((IMixinDamageSources)Globals.mc.level.damageSources())
      .invokeSource(DamageTypes.PLAYER_EXPLOSION, null, Globals.mc.player);
   private static final Long2ObjectMap<BlockState> OVERRIDE_STATES = new Long2ObjectArrayMap();
   private static final ThreadLocal<ChunkBlockCache> BLOCK_CACHE = ThreadLocal.withInitial(ChunkBlockCache::new);
   private static final Int2ObjectMap<double[]> SAMPLE_POINTS_CACHE = new Int2ObjectOpenHashMap();

   public static BlockState getBlockState(BlockPos pos) {
      BlockState state;
      return (state = (BlockState)OVERRIDE_STATES.get(pos.asLong())) != null ? state : getBlockStateAt(pos.getX(), pos.getY(), pos.getZ());
   }

   private static boolean canSeePoint(double d, double d2, double d3, Vec3 vec, CollisionContext collisionContext, boolean flag) {
      if (Double.compare(d, vec.x) == 0 && Double.compare(d2, vec.y) == 0 && Double.compare(d3, vec.z) == 0) {
         return true;
      }

      double d4 = Mth.lerp(-1.0E-7, vec.x, d);
      double d5 = Mth.lerp(-1.0E-7, vec.y, d2);
      double d6 = Mth.lerp(-1.0E-7, vec.z, d3);
      double d7 = Mth.lerp(-1.0E-7, d, vec.x);
      double d8 = Mth.lerp(-1.0E-7, d2, vec.y);
      double d9 = Mth.lerp(-1.0E-7, d3, vec.z);
      int n = Mth.floor(d7);
      int n2 = Mth.floor(d8);
      int n3 = Mth.floor(d9);
      MutableBlockPos mutableBlockPos = new MutableBlockPos(n, n2, n3);
      BlockHitResult hit;
      if ((hit = clipBlock(d, d2, d3, vec, mutableBlockPos, collisionContext, flag)) != null) {
         if (hit.getType() == Type.MISS) {
            return true;
         } else {
            return false;
         }
      } else {
         double d10 = d4 - d7;
         double d11 = d5 - d8;
         double d12 = d6 - d9;
         int n4 = Mth.sign(d10);
         int n5 = Mth.sign(d11);
         int n6 = Mth.sign(d12);
         double d13 = n4 == 0 ? Double.MAX_VALUE : n4 / d10;
         double d14 = n5 == 0 ? Double.MAX_VALUE : n5 / d11;
         double d15 = n6 == 0 ? Double.MAX_VALUE : n6 / d12;
         double d16 = d13 * (n4 > 0 ? 1.0 - Mth.frac(d7) : Mth.frac(d7));
         double d17 = d14 * (n5 > 0 ? 1.0 - Mth.frac(d8) : Mth.frac(d8));
         double d18 = d15 * (n6 > 0 ? 1.0 - Mth.frac(d9) : Mth.frac(d9));

         while (d16 <= 1.0 || d17 <= 1.0 || d18 <= 1.0) {
            double d19;
            if (d16 < d17) {
               if (d16 < d18) {
                  n += n4;
                  d16 += d13;
                  d19 = d;
               } else {
                  n3 += n6;
                  d18 += d15;
                  d19 = d;
               }
            } else if (d17 < d18) {
               n2 += n5;
               d17 += d14;
               d19 = d;
            } else {
               n3 += n6;
               d18 += d15;
               d19 = d;
            }

            BlockHitResult hit2;
            if ((hit2 = clipBlock(d19, d2, d3, vec, mutableBlockPos.set(n, n2, n3), collisionContext, flag)) != null) {
               if (hit2.getType() == Type.MISS) {
                  return true;
               }

               return false;
            }
         }

         return true;
      }
   }

   public static float calculateCrystalDamage(EndCrystal endCrystal, LivingEntity living, boolean flag, int n) {
      return calculateExplosionDamage(endCrystal.position(), 6.0F, damageSource, living, flag, n);
   }

   public static BlockState getBlockStateAt(int n, int n2, int n3) {
      if (Globals.mc.level.isOutsideBuildHeight(n2)) {
         return Blocks.VOID_AIR.defaultBlockState();
      }

      ChunkBlockCache chunkBlockCache;
      if ((chunkBlockCache = BLOCK_CACHE.get()).level != Globals.mc.level) {
         chunkBlockCache.level = Globals.mc.level;
         chunkBlockCache.chunkAccess = null;
         chunkBlockCache.levelChunkSection = null;
         chunkBlockCache.chunkX = chunkBlockCache.chunkZ = chunkBlockCache.sectionIndex = Integer.MIN_VALUE;
      }

      int n4 = n >> 4;
      int n5 = n3 >> 4;
      if (n4 != chunkBlockCache.chunkX || n5 != chunkBlockCache.chunkZ) {
         chunkBlockCache.chunkX = n4;
         chunkBlockCache.chunkZ = n5;
         chunkBlockCache.chunkAccess = Globals.mc.level.getChunk(n4, n5, ChunkStatus.FULL, false);
         chunkBlockCache.sectionIndex = Integer.MIN_VALUE;
      }

      if (chunkBlockCache.chunkAccess == null) {
         return Blocks.AIR.defaultBlockState();
      }

      int n6;
      if ((n6 = Globals.mc.level.getSectionIndex(n2)) != chunkBlockCache.sectionIndex) {
         LevelChunkSection[] levelChunkSections = chunkBlockCache.chunkAccess.getSections();
         ChunkBlockCache chunkBlockCache2;
         if (n6 >= 0 && n6 < levelChunkSections.length) {
            chunkBlockCache2 = chunkBlockCache;
            chunkBlockCache.levelChunkSection = levelChunkSections[n6];
         } else {
            chunkBlockCache2 = chunkBlockCache;
            chunkBlockCache.levelChunkSection = null;
         }

         chunkBlockCache2.sectionIndex = n6;
      }

      return chunkBlockCache.levelChunkSection != null && !chunkBlockCache.levelChunkSection.hasOnlyAir() ? chunkBlockCache.levelChunkSection.getBlockState(n & 15, n2 & 15, n3 & 15) : Blocks.AIR.defaultBlockState();
   }

   private static BlockHitResult clipBlock(double d, double d2, double d3, Vec3 vec, BlockPos pos, CollisionContext collisionContext, boolean flag) {
      BlockState state;
      if (!(state = getBlockState(pos)).isAir() && (!flag || !(state.getBlock().getExplosionResistance() < 1200.0F))) {
         if (vec.distanceToSqr(d, d2, d3) < 1.0E-7) {
            return null;
         }

         VoxelShape shape;
         return (shape = state.getCollisionShape(Globals.mc.level, pos, collisionContext)).isEmpty() ? null : shape.clip(new Vec3(d, d2, d3), vec, pos);
      } else {
         return null;
      }
   }

   private static float getExposure(Vec3 vec, LivingEntity living, boolean flag, int n) {
      double[] doubles;
      AABB box;
      if ((doubles = getSamplePoints(box = ((IMixinEntity)living).getDimensions().makeBoundingBox(MotionPredictor.predictEntity(living, n)))).length == 0) {
         return 0.0F;
      }

      CollisionContext collisionContext = CollisionContext.of(living);
      int n2 = 0;

      for (int i = 0; i < doubles.length; ) {
         double d = doubles[i] + box.minX;
         if (canSeePoint(d, doubles[i + 1] + box.minY, doubles[i + 2] + box.minZ, vec, collisionContext, flag)) {
            n2++;
         }

         i += 3;
      }

      int n3 = doubles.length / 3;
      return (float)n2 / n3;
   }

   public static BlockPos[] getCrystalOffsets(BlockPos pos, boolean flag) {
      BlockPos pos2 = pos;
      BlockState state;
      if (!(state = Globals.mc.level.getBlockState(pos2)).isAir() && (state.getBlock() instanceof AbstractChestBlock || state.getBlock() instanceof SkullBlock)) {
         pos2 = pos2.above();
      }

      if (flag) {
         BlockPos[] positions = new BlockPos[]{pos2, null, null, null, null};
         positions[1] = pos2.offset(Direction.NORTH.getUnitVec3i());
         positions[2] = pos2.offset(Direction.SOUTH.getUnitVec3i());
         positions[3] = pos2.offset(Direction.WEST.getUnitVec3i());
         positions[4] = pos2.offset(Direction.EAST.getUnitVec3i());
         return positions;
      } else {
         BlockPos[] positions2 = new BlockPos[]{pos2.offset(Direction.NORTH.getUnitVec3i()), null, null, null};
         positions2[1] = pos2.offset(Direction.SOUTH.getUnitVec3i());
         positions2[2] = pos2.offset(Direction.WEST.getUnitVec3i());
         positions2[3] = pos2.offset(Direction.EAST.getUnitVec3i());
         return positions2;
      }
   }

   public static float calculateExplosionDamage(Vec3 vec, float f, DamageSource damageSource2, LivingEntity living, boolean flag, int n) {
      Player player;
      if (living instanceof Player && (player = (Player)living).isCreative()) {
         return 0.0F;
      }

      Warden warden;
      if ((!(living instanceof Warden) || !(warden = (Warden)living).ignoreExplosion(null)) && !(living instanceof ArmorStand)) {
         float f2 = f * 2.0F;
         if (vec.distanceToSqr(living.position()) > f2 * f2) {
            return 0.0F;
         }

         double d = Math.sqrt(MotionPredictor.predictEntity(living, n).distanceToSqr(vec)) / f2;
         double d2;
         double d3 = d2 = (1.0 - d) * getExposure(vec, living, flag, n);
         float f3 = (int)((d3 * d3 + d2) / 2.0 * 7.0 * f2 + 1.0);
         if (living instanceof Player) {
            if (damageSource2.scalesWithDifficulty()) {
               f3 = switch (DamageSwitchMap.ints[Globals.mc.level.getDifficulty().ordinal()]) {
                  case 1 -> Math.min(f3 / 2.0F + 1.0F, f3);
                  case 2 -> f3;
                  case 3, 4 -> f3 * 3.0F / 2.0F;
                  default -> throw new MatchException(null, null);
               };
            }

            if (f3 == 0.0F) {
               return 0.0F;
            }
         }

         if (!damageSource2.is(DamageTypeTags.BYPASSES_ARMOR)) {
            f3 = CombatRules.getDamageAfterAbsorb(living, f3, damageSource2, living.getArmorValue(), (float)living.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
         }

         if (!damageSource2.is(DamageTypeTags.BYPASSES_EFFECTS)) {
            if (living.hasEffect(MobEffects.RESISTANCE) && !damageSource2.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
               int n2 = living.getEffect(MobEffects.RESISTANCE).getAmplifier();
               f3 = Math.max(f3 * (25 - (n2 + 1) * 5) / 25.0F, 0.0F);
            }

            if (f3 <= 0.0F) {
               return 0.0F;
            }

            float f4;
            if (!damageSource2.is(DamageTypeTags.BYPASSES_ENCHANTMENTS) && (f4 = ItemEnchantHelper.getDamageProtection(living, damageSource2)) > 0.0F) {
               return CombatRules.getDamageAfterMagicAbsorb(f3, f4);
            }
         }

         return Math.max(f3, 0.0F);
      } else {
         return 0.0F;
      }
   }

   public static double[] getSamplePoints(AABB box) {
      AABB box2;
      double d = 1.0 / (((box2 = box.move(-box.minX, -box.minY, -box.minZ)).maxX - box2.minX) * 2.0 + 1.0);
      double d2 = 1.0 / ((box2.maxY - box2.minY) * 2.0 + 1.0);
      double d3 = 1.0 / ((box2.maxZ - box2.minZ) * 2.0 + 1.0);
      if (!(d < 0.0) && !(d2 < 0.0) && !(d3 < 0.0)) {
         int n = box2.hashCode();
         double[] doubles;
         if ((doubles = (double[])SAMPLE_POINTS_CACHE.get(n)) != null) {
            return doubles;
         }

         double d4 = (1.0 - Math.floor(1.0 / d) * d) / 2.0;
         double d5 = (1.0 - Math.floor(1.0 / d3) * d3) / 2.0;
         DoubleArrayList doubleArrayList = new DoubleArrayList();

         for (double d6 = 0.0; d6 <= 1.0; d6 += d) {
            double d7 = Mth.lerp(d6, box2.minX, box2.maxX) + d4;

            for (double d8 = 0.0; d8 <= 1.0; d8 += d2) {
               double d9 = Mth.lerp(d8, box2.minY, box2.maxY);

               for (double d10 = 0.0; d10 <= 1.0; ) {
                  double d11 = Mth.lerp(d10, box2.minZ, box2.maxZ) + d5;
                  doubleArrayList.add(d7);
                  doubleArrayList.add(d9);
                  doubleArrayList.add(d11);
                  d10 += d3;
               }
            }
         }

         double[] doubles2 = doubleArrayList.toDoubleArray();
         SAMPLE_POINTS_CACHE.put(n, doubles2);
         return doubles2;
      } else {
         return new double[0];
      }
   }

   public static float calculateCrystalDamageAtBlock(BlockPos pos, LivingEntity living, boolean flag, int n) {
      return calculateExplosionDamage(Vec3.upFromBottomCenterOf(pos, 1.0), 6.0F, damageSource, living, flag, n);
   }

   public static void setBlockState(BlockPos pos, BlockState state) {
      if (state == null) {
         OVERRIDE_STATES.remove(pos.asLong());
      } else {
         OVERRIDE_STATES.put(pos.asLong(), state);
      }
   }
}
