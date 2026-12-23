package org.rusherhack.client;

import java.util.ArrayList;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinThrowableProjectile;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.module.combat.BowAimbot;

public final class ProjectilePredictor implements Globals {
   public static PredictedPath predictFishingHook(LivingEntity living, int n) {
      float f = Mth.cos(-living.getYRot() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f2 = Mth.sin(-living.getYRot() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f3 = -Mth.cos(-living.getXRot() * (float) (Math.PI / 180.0));
      float f4 = Mth.sin(-living.getXRot() * (float) (Math.PI / 180.0));
      DeltaTracker deltaTracker = Globals.mc.getDeltaTracker();
      Vec3 vec = living.getEyePosition(deltaTracker.getGameTimeDeltaPartialTick(true)).subtract(f2 * 0.3, 0.0, f * 0.3);
      Vec3 vec2 = new Vec3(-f2, Mth.clamp(-(f4 / f3), -5.0F, 5.0F), -f);
      Vec3 vec3 = vec2.scale(0.6 / vec2.length() + 0.5);
      ArrayList list;
      (list = new ArrayList()).add(vec.add(vec3.multiply(0.25, 0.25, 0.25)));
      HitResult hit = null;
      FishingHook fishingHook = new FishingHook(EntityType.FISHING_BOBBER, Globals.mc.level);
      int n2 = 0;

      for (int i = n2; i < n; i = n2) {
         BlockPos pos = WorldUtils.getBlockPos(vec);
         FluidState fluidState = Globals.mc.level.getFluidState(pos);
         float f5 = 0.0F;
         if (fluidState.is(FluidTags.WATER)) {
            f5 = fluidState.getHeight(Globals.mc.level, pos);
         }

         if (f5 > 0.0F) {
            double d;
            if (Math.abs(d = vec.y + vec3.y - pos.getY() - f5) < 0.01) {
               d += Math.signum(d) * 0.1;
            }

            vec3 = new Vec3(vec3.x * 0.9, vec3.y - d * 0.5 * 0.2, vec3.z * 0.9);
         }

         fishingHook.setPos(vec);
         fishingHook.setDeltaMovement(vec3);
         if ((hit = ProjectileUtil.getHitResultOnMoveVector(fishingHook, a -> {
            if (!a.canBeHitByProjectile() && (!a.isAlive() || !(a instanceof ItemEntity))) {
               return false;
            }

            return true;
         })).getType() != Type.MISS) {
            list.add(hit.getLocation());
            return new PredictedPath(list, hit);
         }

         vec = vec.add(vec3);
         if (!fluidState.is(FluidTags.WATER)) {
            vec3 = vec3.add(0.0, -0.03, 0.0);
         }

         vec3 = vec3.scale(0.92);
         n2++;
         list.add(vec);
      }

      return new PredictedPath(list, hit);
   }

   public static PredictedPath predictProjectile(Projectile projectile, int n) {
      double d = 0.0;
      ProjectileType projectileType = ProjectileType.OTHER;
      Projectile projectile2;
      if (projectile instanceof ThrowableProjectile) {
         ThrowableProjectile throwableProjectile;
         d = ((IMixinThrowableProjectile)(throwableProjectile = (ThrowableProjectile)projectile)).invokeGetGravity();
         projectileType = ProjectileType.THROWN_ITEM;
         projectile2 = projectile;
      } else {
         if (projectile instanceof Arrow) {
            d = 0.05;
         }

         projectile2 = projectile;
      }

      Vec3 vec = projectile2.position();
      Vec3 vec2 = projectile.getDeltaMovement();
      return simulatePath(vec, vec2, n, d, projectileType);
   }

   public static PredictedPath predictHeldItem(LivingEntity living, boolean flag, int n) {
      ProjectileStats projectileStats;
      if ((projectileStats = getProjectileStats(living, flag)) == null) {
         return null;
      }

      if (projectileStats.projectileType() == ProjectileType.FISHING_HOOK) {
         return predictFishingHook(living, n);
      }

      DeltaTracker deltaTracker = Globals.mc.getDeltaTracker();
      float f = deltaTracker.getGameTimeDeltaPartialTick(true);
      Vec3 vec = living.getEyePosition(f);
      double d = projectileStats.amount();
      double d2 = projectileStats.amount2();
      float f2 = projectileStats.value();
      float f3;
      float f4;
      if (living instanceof LocalPlayer && BowAimbot.INSTANCE.hasTarget()) {
         float[] floats = BowAimbot.INSTANCE.getAimRotations();
         f4 = floats[0];
         f3 = floats[1];
      } else {
         f4 = living.getYRot();
         f3 = living.getXRot();
      }

      Vec3 vec2 = new Vec3(Math.cos(f4 / 180.0F * (float) Math.PI) * 0.2F, 0.1, Math.sin(f4 / 180.0F * (float) Math.PI) * 0.2F);
      Vec3 vec3 = vec.subtract(vec2);
      double d3 = -Math.sin(f4 * (Math.PI / 180.0)) * Math.cos(f3 * (Math.PI / 180.0));
      double d4 = -Math.sin((f3 + f2) * (float) (Math.PI / 180.0));
      double d5 = Math.cos(f4 * (Math.PI / 180.0)) * Math.cos(f3 * (Math.PI / 180.0));
      Vec3 vec4 = new Vec3(d3, d4, d5).normalize().scale(d2);
      return simulatePath(vec3, vec4, n, d, projectileStats.projectileType());
   }

   private static ProjectileStats getProjectileStats(LivingEntity living, boolean flag) {
      float f = 0.0F;
      InteractionHand[] interactionHands;
      int n = (interactionHands = InteractionHand.values()).length;
      int n2;
      int n3 = n2 = 0;

      double d;
      double d2;
      ProjectileType projectileType;
      while (true) {
         if (n3 >= n) {
            return null;
         }

         float f2;
         label120: {
            InteractionHand hand = interactionHands[n2];
            if (!living.equals(Globals.mc.player)
               || hand != InteractionHand.OFF_HAND
               || !InteractionHelper.canUseItem(Globals.mc.player.getMainHandItem(), Globals.mc.hitResult)) {
               ItemStack stack;
               if ((stack = living.getItemInHand(hand)).is(Items.BOW)) {
                  f2 = 1.0F;
                  if (living.isUsingItem()) {
                     f2 = BowItem.getPowerForTime(living.getTicksUsingItem());
                     break label120;
                  }

                  if (!flag) {
                     break label120;
                  }
               } else if (stack.is(Items.CROSSBOW)) {
                  if (!flag || CrossbowItem.isCharged(stack)) {
                     ChargedProjectiles chargedProjectiles;
                     d = (chargedProjectiles = stack.get(DataComponents.CHARGED_PROJECTILES)) != null && chargedProjectiles.contains(Items.FIREWORK_ROCKET) ? 0.0 : 0.05;
                     d2 = chargedProjectiles != null && chargedProjectiles.contains(Items.FIREWORK_ROCKET) ? 1.6F : 3.15F;
                     projectileType = ProjectileType.OTHER;
                     break;
                  }
               } else if (stack.is(Items.TRIDENT) && !ItemEnchantHelper.hasRiptide(stack)) {
                  if (!flag || living.getTicksUsingItem() >= 10) {
                     d = 0.05;
                     d2 = 2.5;
                     projectileType = ProjectileType.OTHER;
                     break;
                  }
               } else {
                  if (stack.is(Items.EXPERIENCE_BOTTLE)) {
                     d = 0.07;
                     d2 = 0.7;
                     f = -20.0F;
                     projectileType = ProjectileType.THROWN_ITEM;
                     break;
                  }

                  if (stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION)) {
                     d = 0.05;
                     d2 = 0.5;
                     f = -20.0F;
                     projectileType = ProjectileType.THROWN_ITEM;
                     break;
                  }

                  if (stack.is(Items.SNOWBALL) || stack.is(Items.EGG) || stack.is(Items.ENDER_PEARL)) {
                     d = 0.03;
                     d2 = 1.5;
                     projectileType = ProjectileType.THROWN_ITEM;
                     break;
                  }

                  if (stack.is(Items.FISHING_ROD)) {
                     d = 0.03;
                     d2 = 0.3;
                     projectileType = ProjectileType.FISHING_HOOK;
                     break;
                  }
               }
            }

            n3 = ++n2;
            continue;
         }

         d = 0.05;
         d2 = f2 * 3.0;
         projectileType = ProjectileType.OTHER;
         break;
      }

      return new ProjectileStats(d, d2, f, projectileType);
   }

   private static PredictedPath simulatePath(Vec3 vec, Vec3 vec2, int n, double d, ProjectileType projectileType) {
      Vec3 vec3 = vec2;
      Vec3 vec4 = vec;
      ArrayList list;
      (list = new ArrayList()).add(vec4.add(vec3.multiply(0.25, 0.25, 0.25)));
      HitResult hit = null;
      if (d == 0.0) {
         n /= 10;
      }

      for (int i = 0; i < n; ) {
         LocalPlayer player = Globals.mc.player;
         AABB box = Globals.mc.player.getBoundingBox().expandTowards(vec3).inflate(1.0, 1.0, 1.0);
         if ((hit = ProjectileUtil.getEntityHitResult(player, vec4, vec4.add(vec3), box, a -> {
            if (!a.isSpectator()) {
               return true;
            } else {
               return false;
            }
         }, 1000.0)) == null) {
            hit = Globals.mc.level.clip(new ClipContext(vec4, vec4.add(vec3), Block.COLLIDER, Fluid.NONE, Globals.mc.player));
         }

         if (hit.getType() != Type.MISS) {
            list.add(hit.getLocation());
            return new PredictedPath(list, hit);
         }

         vec4 = vec4.add(vec3);
         if (projectileType == ProjectileType.THROWN_ITEM) {
            BlockPos pos = WorldUtils.getBlockPos(vec4);
            boolean flag = Globals.mc.level.getFluidState(pos).is(FluidTags.WATER);
            vec3 = vec3.scale(flag ? 0.8 : 0.99);
         }

         vec3 = vec3.add(0.0, -d, 0.0);
         i++;
         list.add(vec4);
      }

      return new PredictedPath(list, hit);
   }
}
