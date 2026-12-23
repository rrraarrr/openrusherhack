package org.rusherhack.client.api.utils;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinEntity;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.utils.objects.PlayerInput;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class PlayerUtils implements Globals {
   private static float fallDistance = 0.0F;

   public static PlayerInput getInput(LocalPlayer player) {
      return player == null ? null : new PlayerInput(player);
   }

   public static double getEntityReach() {
      return Globals.mc.player.entityInteractionRange();
   }

   public static double getCurrentSpeed() {
      if (Globals.mc.player == null) {
         return 0.0;
      }

      Entity entity = Globals.mc.player.getVehicle() != null ? Globals.mc.player.getVehicle() : Globals.mc.player;
      double d = entity.getX() - entity.xOld;
      double d2 = entity.getZ() - entity.zOld;
      return Math.sqrt(d * d + d2 * d2);
   }

   public static List<ItemStack> getArmorStacks() {
      return getArmorStacks(Globals.mc.player);
   }

   public static double getBlockReach() {
      return Globals.mc.player.blockInteractionRange();
   }

   public static double[] getDirectionalSpeed(LocalPlayer player, float f, double d, float f2, float f3) {
      float f4 = f2;
      if (player == null) {
         double[] doubles = new double[]{0.0, 0.0};
         doubles[1] = 0.0;
         return doubles;
      }

      if (f4 != 0.0F) {
         if (f3 > 0.0F) {
            f += f4 > 0.0F ? -45 : 45;
         } else if (f3 < 0.0F) {
            f += f4 > 0.0F ? 45 : -45;
         }

         f3 = 0.0F;
         f4 = f4 > 0.0F ? 1.0F : -1.0F;
      }

      double d2;
      double d3 = Math.cos(d2 = Math.toRadians(f + 90.0F));
      double d4 = Math.sin(d2);
      double d5 = f4 * d * d3 + f3 * d * d4;
      double d6 = f4 * d * d4 - f3 * d * d3;
      double[] doubles2 = new double[]{d5, 0.0};
      doubles2[1] = d6;
      return doubles2;
   }

   public static void setFallDistance(float f) {
      Globals.mc.player.fallDistance = f;
      fallDistance = f;
   }

   public static PlayerInput getInput() {
      return new PlayerInput(Globals.mc.player);
   }

   @Subscribe(priority = -999)
   private static void handleMove(EventMove event) {
      if (event.getY() < 0.0 && !Globals.mc.player.onGround() && !Globals.mc.player.isFallFlying()) {
         fallDistance = fallDistance - (float)event.getY();
      } else {
         fallDistance = 0.0F;
      }
   }

   public static float getFallDistance() {
      return fallDistance;
   }

   public static List<ItemStack> getArmorStacks(LivingEntity living) {
      if (living == null) {
         return List.of();
      }

      ItemStack[] itemStacks = new ItemStack[]{living.getItemBySlot(EquipmentSlot.HEAD), null, null, null};
      itemStacks[1] = living.getItemBySlot(EquipmentSlot.CHEST);
      itemStacks[2] = living.getItemBySlot(EquipmentSlot.LEGS);
      itemStacks[3] = living.getItemBySlot(EquipmentSlot.FEET);
      return Lists.newArrayList(itemStacks);
   }

   public static double[] getDirectionalSpeed(float f, double d) {
      return getDirectionalSpeed(Globals.mc.player, f, d);
   }

   public static BlockPos getEyeBlockPos() {
      return new BlockPos(Globals.mc.player.getBlockX(), Mth.floor(Globals.mc.player.getEyeY()), Globals.mc.player.getBlockZ());
   }

   @Deprecated(forRemoval = true)
   public static boolean hasHorizontalInput() {
      PlayerInput playerInput;
      return (playerInput = getInput()) == null ? false : playerInput.hasHorizontalInput();
   }

   public static boolean isStuck() {
      if (!((IMixinEntity)Globals.mc.player).getStuckSpeedMultiplier().equals(Vec3.ZERO)) {
         return true;
      } else {
         return false;
      }
   }

   public static double[] getDirectionalSpeed(LocalPlayer player, float f, double d) {
      PlayerInput playerInput = getInput(player);
      return getDirectionalSpeed(player, f, d, playerInput.y(), playerInput.x());
   }

   public static double[] getDirectionalSpeed(double d) {
      return getDirectionalSpeed(Globals.mc.player, Globals.mc.player.getYRot(), d);
   }
}
