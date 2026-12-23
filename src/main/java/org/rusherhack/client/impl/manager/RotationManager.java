package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.module.client.RotationsModule;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.packet.IMixinServerboundMovePlayerPacket;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.player.EventTravel;
import org.rusherhack.client.api.events.render.EventRenderEntity$State;
import org.rusherhack.client.api.system.IRotationManager;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput$Builder;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class RotationManager implements IRotationManager, Globals {
   private boolean rotatedThisTick;
   private float pendingYaw;
   private boolean moveFixThisTick;
   private float targetPitch;
   private boolean wasRotating;
   private float targetYaw;
   public float serverPitch;
   private float pendingPitch;
   private boolean rotating = false;
   public float lastSentYaw;
   private boolean wasMoveFix;
   public float lastSentPitch;
   private long lastRotationTime;
   public float serverYaw;

   public boolean isMoveFixActive() {
      if (!this.moveFixThisTick && !this.wasMoveFix) {
         return false;
      }

      return true;
   }

   @Override
   public void updateRotation(float f, float f2, float f3) {
      this.targetYaw = Mth.wrapDegrees(f);
      this.targetPitch = Mth.wrapDegrees(f2);
      float f4 = this.pendingYaw;
      float f5 = this.pendingPitch;
      float f6;
      RotationManager rotationManager;
      if ((f6 = Mth.degreesDifference(Mth.wrapDegrees(this.pendingYaw), this.targetYaw)) > 0.0F) {
         f4 += Math.min(f6, f3);
         rotationManager = this;
      } else {
         if (f6 < 0.0F) {
            f4 += Math.max(f6, -f3);
         }

         rotationManager = this;
      }

      float f7;
      if ((f7 = Mth.degreesDifference(Mth.wrapDegrees(rotationManager.pendingPitch), this.targetPitch)) > 0.0F) {
         f5 += Math.min(f7, f3);
         rotationManager = this;
      } else {
         if (f7 < 0.0F) {
            f5 += Math.max(f7, -f3);
         }

         rotationManager = this;
      }

      rotationManager.serverYaw = f4;
      this.serverPitch = f5;
      this.rotating = true;
      this.lastRotationTime = System.currentTimeMillis();
      this.moveFixThisTick = this.isMoveFixEnabled();
   }

   @Subscribe
   private void onInputTick(EventInputTick event) {
      if (this.isRotating() && (this.moveFixThisTick || this.wasMoveFix)) {
         PlayerInput$Builder text = event.getInput();
         float f;
         float f2 = Mth.sin((f = Globals.mc.player.getYRot()) * (float) Math.PI / 180.0F);
         float f3 = Mth.cos(f * (float) Math.PI / 180.0F);
         float f4 = text.x();
         float f5 = text.y();
         float f6 = f4 * f3 - f5 * f2;
         float f7 = f5 * f3 + f4 * f2;
         float f8 = this.rotating ? this.serverYaw : this.lastSentYaw;
         float f9 = Mth.sin(f8 * (float) Math.PI / 180.0F);
         float f10 = Mth.cos(f8 * (float) Math.PI / 180.0F);
         int[] ints = new int[]{-1, 0, 0};
         ints[1] = 0;
         ints[2] = 1;
         float f11 = Float.MAX_VALUE;
         boolean flag = false;
         boolean flag2 = false;
         boolean flag3 = false;
         boolean flag4 = false;
         int n = ints.length;

         for (int i = 0; i < n; i++) {
            int n2 = ints[i];
            int n3 = ints.length;

            for (int j = 0; j < n3; j++) {
               int n4 = ints[j];
               float f12 = n2 * f10 - n4 * f9;
               float f13 = n4 * f10 + n2 * f9;
               float f14 = f6 - f12;
               float f15 = f7 - f13;
               float f16;
               if ((f16 = Mth.sqrt(f14 * f14 + f15 * f15)) < f11) {
                  f11 = f16;
                  boolean flag5 = n4 == 1;

                  flag = flag5;
                  boolean flag6 = n4 == -1;

                  flag2 = flag6;
                  boolean flag7 = n2 == 1;

                  flag3 = flag7;
                  boolean flag8 = n2 == -1;

                  flag4 = flag8;
               }
            }
         }

         event.getInput().forward(flag).backwards(flag2).left(flag3).right(flag4);
      }
   }

   public void updateRotation(Vec3 vec, BlockPos pos, Direction dir, float f) {
      float f2;
      float f3;
      RotationManager rotationManager;
      label41: {
         Vec3 vec2 = RaycastHelper.getFaceCenter(pos, dir);
         float[] floats = RotationUtils.getRotations(vec, vec2);
         f3 = floats[0];
         f2 = floats[1];
         if (this.isMoveFixEnabled()) {
            float f4;
            float f5 = f4 = Globals.mc.player.getYRot();

            while (f5 < Globals.mc.player.getYRot() + 360.0F) {
               BlockHitResult hit;
               if ((hit = this.raycastBlock(vec, pos, f4, f2)).getType() == Type.MISS || dir != null && dir != hit.getDirection()) {
                  BlockHitResult hit2;
                  if ((hit2 = this.raycastBlock(vec, pos, f4 - 45.0F, f2)).getType() == Type.MISS || dir != null && dir != hit2.getDirection()) {
                     f5 = f4 += 90.0F;
                     continue;
                  }

                  f3 = f4 - 45.0F;
                  rotationManager = this;
                  break label41;
               }

               f3 = f4;
               rotationManager = this;
               break label41;
            }
         }

         rotationManager = this;
      }

      rotationManager.updateRotation(f3, f2, f);
   }

   @Subscribe(priority = -999)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      RotationManager rotationManager;
      if (this.isRotating()) {
         rotationManager = this;
         event.setYaw(this.serverYaw);
         event.setPitch(this.serverPitch);
      } else {
         this.targetYaw = this.serverYaw = Globals.mc.player.getYRot();
         this.targetPitch = this.serverPitch = Globals.mc.player.getXRot();
         rotationManager = this;
      }

      boolean flag = !(event.getYaw() == Globals.mc.player.getYRot() && event.getPitch() == Globals.mc.player.getXRot());

      rotationManager.rotatedThisTick = flag;
      this.pendingYaw = event.getYaw();
      this.pendingPitch = event.getPitch();
   }

   @Override
   public void updateRotation(BlockPos pos, Direction dir, float f) {
      Vec3 vec = Globals.mc.player.getEyePosition();
      this.updateRotation(vec, pos, dir, f);
   }

   @Override
   public void updateRotation(BlockHitResult hit, float f) {
      Vec3 vec;
      if (!(vec = hit.getLocation()).equals(Vec3.ZERO) && !vec.equals(Vec3.atCenterOf(hit.getBlockPos()))) {
         float[] floats = RotationUtils.getRotations(vec);
         float f2 = floats[0];
         this.updateRotation(f2, floats[1], f);
      } else {
         this.updateRotation(hit.getBlockPos(), hit.getDirection(), f);
      }
   }

   @Override
   public void updateRotation(Entity entity, float f) {
      float[] floats = RotationUtils.getRotations(RaycastHelper.getClosestPointOnEntity(entity, true));
      float f2 = floats[0];
      this.updateRotation(f2, floats[1], f);
   }

   @Deprecated
   public boolean isAimingAtEntity(Entity entity, float f, float f2) {
      return RaycastHelper.isAimingAtEntity(entity, f, f2);
   }

   public BlockHitResult raycastBlock(BlockPos pos, float f, float f2) {
      Vec3 vec = Globals.mc.player.getEyePosition();
      return this.raycastBlock(vec, pos, f, f2);
   }

   @Subscribe(stage = Stage.ALL, priority = -999)
   private void onPacketSend(EventPacket$Send send) {
      ServerboundMovePlayerPacket packet;
      Packet packet2;
      if ((packet2 = send.getPacket()) instanceof ServerboundMovePlayerPacket && (packet = (ServerboundMovePlayerPacket)packet2).hasRotation()) {
         if (send.getStage().equals(Stage.PRE) && this.rotatedThisTick) {
            IMixinServerboundMovePlayerPacket serverboundMovePlayerPacket = (IMixinServerboundMovePlayerPacket)packet;
            serverboundMovePlayerPacket.setYaw(this.pendingYaw);
            serverboundMovePlayerPacket.setPitch(this.pendingPitch);
         }

         this.lastSentYaw = packet.getYRot(-999.0F);
         this.lastSentPitch = packet.getXRot(-999.0F);
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundPlayerPositionPacket) {
         this.rotatedThisTick = false;
      }
   }

   @Override
   public boolean isLookingAt(BlockPos pos, Direction dir) {
      BlockHitResult hit;
      if ((hit = this.getLookRaycast(pos)).getType() == Type.MISS || dir != null && dir != hit.getDirection()) {
         return false;
      }

      return true;
   }

   public boolean isMoveFixEnabled() {
      return (Boolean)RotationsModule.INSTANCE.moveFix.getValue();
   }

   @Override
   public BlockHitResult getLookRaycast(BlockPos pos) {
      return this.raycastBlock(pos, this.lastSentYaw, this.lastSentPitch);
   }

   @Subscribe(priority = -999)
   private void onTravel(EventTravel event) {
      if ((this.moveFixThisTick || this.wasMoveFix) && this.isRotating()) {
         event.setYaw(this.rotating ? this.serverYaw : this.lastSentYaw);
         event.setPitch(this.rotating ? this.serverPitch : this.lastSentPitch);
      }
   }

   @Override
   public boolean isLookingAt(Entity entity) {
      return this.isAimingAtEntity(entity, this.lastSentYaw, this.lastSentPitch);
   }

   public RotationManager() {
      this.wasRotating = false;
      this.lastRotationTime = 0L;
      this.rotatedThisTick = false;
      this.moveFixThisTick = false;
      this.wasMoveFix = false;
      RusherHackClient.eventBus.subscribe(this);
   }

   private BlockHitResult raycastBlock(Vec3 vec, BlockPos pos, float f, float f2) {
      BlockHitResult hit;
      Vec3 vec2;
      return (
               hit = RaycastHelper.clipBlock(
                  vec,
                  vec2 = vec.add(Vec3.directionFromRotation(f2, f).scale(vec.distanceTo(Vec3.atCenterOf(pos)))),
                  pos,
                  Globals.mc.level.getBlockState(pos),
                  Block.OUTLINE,
                  Fluid.NONE,
                  CollisionContext.of(Globals.mc.player)
               )
            )
            == null
         ? BlockHitResult.miss(vec2, Direction.getApproximateNearest(vec.subtract(vec2)), BlockPos.containing(vec2))
         : hit;
   }

   @Subscribe
   private void onRenderEntityState(EventRenderEntity$State state) {
      Entity entity;
      EntityRenderState entityRenderState;
      if ((entity = state.getEntity()) instanceof LocalPlayer
         && entity.equals(Globals.mc.player)
         && (entityRenderState = state.getRenderState()) instanceof LivingEntityRenderState) {
         LivingEntityRenderState livingEntityRenderState = (LivingEntityRenderState)entityRenderState;
         if (this.isRotating()) {
            livingEntityRenderState.bodyRot = this.serverYaw;
            livingEntityRenderState.xRot = this.serverPitch;
         }
      }
   }

   public boolean isRotating() {
      if (!this.rotating && !this.wasRotating) {
         return false;
      }

      return true;
   }

   @Subscribe(priority = 1000, stage = Stage.PRE)
   private void onUpdate(EventUpdate event) {
      this.wasRotating = this.rotating;
      this.rotating = this.rotatedThisTick = false;
      this.wasMoveFix = this.moveFixThisTick;
      this.moveFixThisTick = false;
   }
}
