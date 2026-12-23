package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.impl.baritone.BaritonePathHelper;
import org.rusherhack.client.impl.util.enums.JesusMode;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.packet.IMixinServerboundMovePlayerPacket;
import org.rusherhack.client.api.accessors.packet.IMixinServerboundMoveVehiclePacket;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput$Builder;
import org.rusherhack.client.impl.events.game.EventBlockCollisionShape;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class Jesus extends ToggleableModule {
   private int tickCounter;
   private boolean unusedFlag;
   private final EnumSetting<JesusMode> mode = new EnumSetting<>("Mode", JesusMode.SOLID);

   public static boolean isAboveLiquid(Entity entity) {
      return isAboveLiquid(entity, false);
   }

   public static BlockState getBlockStateAtOffset(Entity entity, double d) {
      if (entity == null) {
         return null;
      }

      Vec3 vec = entity.position();
      BlockPos pos = entity.blockPosition();
      double d2 = vec.y + d;
      BlockPos pos2 = new BlockPos(pos.getX(), Mth.floor(d2), pos.getZ());
      BlockState state;
      return (state = Globals.mc.level.getBlockState(pos2)).getBlock() instanceof LiquidBlockContainer && !state.isSolid()
         ? state.getBlock().getFluidState(state).createLegacyBlock()
         : state;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.mode.getValue() != JesusMode.DOLPHIN) {
         Entity entity;
         if ((entity = Globals.mc.player.getControlledVehicle()) != null && isInLiquid(entity) && !(entity instanceof Boat)) {
            entity.setDeltaMovement(entity.getDeltaMovement().x, 0.1, entity.getDeltaMovement().z);
         }
      }
   }

   @Subscribe
   private void onBlockCollisionShape(EventBlockCollisionShape event) {
      if (this.mode.getValue() != JesusMode.DOLPHIN) {
         if (!Globals.mc.level.getFluidState(event.getBlockPos()).is(Fluids.EMPTY)) {
            if (!Globals.mc.player.isInWater() && !Globals.mc.player.isInLava()) {
               if (!Globals.mc.player.isShiftKeyDown() && !(PlayerUtils.getFallDistance() > 3.0F)) {
                  boolean flag = isInLiquid(Globals.mc.player);
                  boolean flag2 = !(!isAboveLiquid(Globals.mc.player, false) && !isAboveLiquid(Globals.mc.player.getControlledVehicle(), false));

                  boolean flag3 = flag2;
                  if (!flag && flag3 && Globals.mc.player.position().y >= event.getBlockPos().getY()) {
                     flag2 = true;
                  } else {
                     flag2 = false;
                  }

                  boolean flag4 = flag2;
                  if (flag4) {
                     if (event.getVoxelShape().isEmpty()) {
                        VoxelShape shape;
                        EventBlockCollisionShape event2;
                        if (!this.mode.getValue().equals(JesusMode.SOLID) && !this.mode.getValue().equals(JesusMode.STRICT)) {
                           shape = Shapes.create(new AABB(0.0, 0.0, 0.0, 1.0, 0.9, 1.0));
                           event2 = event;
                        } else if (this.mode.getValue().equals(JesusMode.STRICT) && Globals.mc.player.getControlledVehicle() != null) {
                           shape = Shapes.block();
                           event2 = event;
                        } else {
                           shape = Shapes.create(new AABB(0.0, 0.0, 0.0, 1.0, 0.99, 1.0));
                           event2 = event;
                        }

                        event2.setVoxelShape(shape);
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void setToggled(boolean flag) {
      super.setToggled(flag);
      BaritonePathHelper.baritoneController.setAssumeWalkOnLiquid(flag);
   }

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (this.mode.getValue() != JesusMode.DOLPHIN) {
         if (isInLiquid(Globals.mc.player) && !Globals.mc.player.isShiftKeyDown()) {
            Globals.mc.player.setDeltaMovement(Globals.mc.player.getDeltaMovement().x, 0.1, Globals.mc.player.getDeltaMovement().z);
         }
      }
   }

   public Jesus() {
      super("Jesus", "Allows you to walk on water", ModuleCategory.MOVEMENT);
      this.tickCounter = 0;
      this.registerSettings(new Setting[]{this.mode});
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   public static boolean isOnSolid(Entity entity, boolean flag, double d) {
      if (entity == null) {
         return false;
      } else {
         double d2 = entity.position().y - d;
         if (!flag) {
            BlockState state;
            return (state = getBlockStateAtOffset(entity, -d)) == null ? false : state.isSolid();
         } else {
            AABB box = entity.getBoundingBox();
            int n = Mth.floor(box.minX);
            int n2 = Mth.ceil(box.maxX);
            int n3 = Mth.floor(box.minZ);
            int n4 = Mth.ceil(box.maxZ);
            BlockPos pos = new BlockPos(n, Mth.floor(d2), n3);
            if (Globals.mc.level.getBlockState(pos).isSolid()) {
               return true;
            } else {
               BlockPos pos2 = new BlockPos(n2, Mth.floor(d2), n3);
               if (Globals.mc.level.getBlockState(pos2).isSolid()) {
                  return true;
               } else {
                  BlockPos pos3 = new BlockPos(n, Mth.floor(d2), n4);
                  if (Globals.mc.level.getBlockState(pos3).isSolid()) {
                     return true;
                  } else {
                     BlockPos pos4 = new BlockPos(n2, Mth.floor(d2), n4);
                     return Globals.mc.level.getBlockState(pos4).isSolid();
                  }
               }
            }
         }
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      if (this.mode.getValue().equals(JesusMode.SOLID) && receive.getPacket() instanceof ClientboundMoveVehiclePacket) {
         receive.setCancelled(true);
      }
   }

   public static boolean isInLiquid(Entity entity) {
      if (entity.isSpectator()) {
         return false;
      }

      BlockState state;
      return (state = getBlockStateAtOffset(entity, 0.01)) == null ? false : state.getBlock() instanceof LiquidBlock;
   }

   public static boolean isAboveLiquid(Entity entity, boolean flag) {
      double d = -(flag ? 0.03 : (entity == Globals.mc.player ? 0.2 : 0.5));
      BlockState state;
      return (state = getBlockStateAtOffset(entity, d)) == null ? false : state.getBlock() instanceof LiquidBlock;
   }

   @Subscribe
   private void onInputTick(EventInputTick event) {
      if (this.mode.getValue() == JesusMode.DOLPHIN && isInLiquid(Globals.mc.player)) {
         PlayerInput$Builder text = event.getInput();
         text.jump(true);
      }
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      if (this.mode.getValue() != JesusMode.DOLPHIN) {
         Packet packet;
         if ((packet = send.getPacket()) instanceof ServerboundMovePlayerPacket) {
            ServerboundMovePlayerPacket packet2;
            IMixinServerboundMovePlayerPacket serverboundMovePlayerPacket = (IMixinServerboundMovePlayerPacket)(packet2 = (ServerboundMovePlayerPacket)packet);
            if (this.mode.getValue().equals(JesusMode.STRICT)) {
               if (!isOnSolid(Globals.mc.player, true, 0.01)
                  && !isInLiquid(Globals.mc.player)
                  && !Globals.mc.player.horizontalCollision
                  && isAboveLiquid(Globals.mc.player, false)) {
                  int n;
                  IMixinServerboundMovePlayerPacket serverboundMovePlayerPacket2;
                  if ((n = Globals.mc.player.tickCount % 2) == 0) {
                     serverboundMovePlayerPacket2 = serverboundMovePlayerPacket;
                     serverboundMovePlayerPacket.setY(packet2.getY(Globals.mc.player.getY()) - 0.1);
                  } else {
                     serverboundMovePlayerPacket2 = serverboundMovePlayerPacket;
                     serverboundMovePlayerPacket.setY(packet2.getY(Globals.mc.player.getY()) - 0.11);
                  }

                  serverboundMovePlayerPacket2.setOnGround(false);
                  return;
               }

               this.tickCounter = 0;
               return;
            }

            this.tickCounter = 0;
            int n2;
            if (isAboveLiquid(Globals.mc.player, true)
               && !isInLiquid(Globals.mc.player)
               && !isOnSolid(Globals.mc.player, false, 0.01)
               && (n2 = Globals.mc.player.tickCount % 2) == 0) {
               serverboundMovePlayerPacket.setY(packet2.getY(Globals.mc.player.getY()) + 0.02);
               return;
            }
         } else {
            Entity entity = Globals.mc.player.getControlledVehicle();
            Packet packet3;
            if ((packet3 = send.getPacket()) instanceof ServerboundMoveVehiclePacket) {
               ServerboundMoveVehiclePacket packet4 = (ServerboundMoveVehiclePacket)packet3;
               if (entity != null) {
                  if (!isOnSolid(entity, true, 0.01) && this.mode.getValue().equals(JesusMode.STRICT)) {
                     IMixinServerboundMoveVehiclePacket serverboundMoveVehiclePacket = (IMixinServerboundMoveVehiclePacket)(Object)packet4;
                     if (isAboveLiquid(entity, true) && !isInLiquid(entity)) {
                        if (!isOnSolid(entity, true, 0.01)) {
                           double d = 0.2 + new Random().nextDouble() / 3.0;
                           serverboundMoveVehiclePacket.setPosition(packet4.position().subtract(0.0, d, 0.0));
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
