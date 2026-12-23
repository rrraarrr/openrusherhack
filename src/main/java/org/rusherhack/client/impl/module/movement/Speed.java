package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.impl.util.enums.MovementMode;
import org.rusherhack.client.impl.module.player.TickShift;

import java.util.List;
import java.util.Random;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinLocalPlayer;
import org.rusherhack.client.api.accessors.packet.IMixinServerboundMovePlayerPacket;
import org.rusherhack.client.api.events.client.EventTimerSpeed;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.MathUtils;

public final class Speed extends ToggleableModule {
   private int setbackTicks;
   private double lastSpeed;
   public static Speed INSTANCE;
   private final BooleanSetting onGroundStrict = new BooleanSetting("OnGroundStrict", false).setVisibility(() -> this.mode.getValue().equals(MovementMode.ON_GROUND));
   public static boolean paused = false;
   private final BooleanSetting timer = new BooleanSetting("Timer", true).setVisibility(() -> !this.mode.getValue().equals(MovementMode.VANILLA) && !this.mode.getValue().equals(MovementMode.ENTITY));
   public final EnumSetting<MovementMode> mode = new EnumSetting<>("Mode", MovementMode.STRAFE);
   private final BooleanSetting autoSprint = new BooleanSetting("AutoSprint", false);
   private final BooleanSetting water = new BooleanSetting("Water", false).setVisibility(() -> !this.mode.getValue().equals(MovementMode.ENTITY));
   private int stage;
   private float timerSpeed;
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 5.0F, 0.0F, 10.0F).setVisibility(() -> this.mode.getValue().equals(MovementMode.VANILLA));
   private double moveSpeed;
   private final BooleanSetting strict = new BooleanSetting("Strict", false).setVisibility(() -> this.mode.getValue().equals(MovementMode.STRAFE));
   private boolean alternateTick;

   public double getBaseMoveSpeed() {
      double d = 0.2873;
      if (Globals.mc.player != null && Globals.mc.player.hasEffect(MobEffects.SPEED)) {
         int n = Globals.mc.player.getEffect(MobEffects.SPEED).getAmplifier();
         d *= 1.0 + 0.2 * (n + 1);
      }

      return d;
   }

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (!paused) {
         double d = Globals.mc.player.getX() - Globals.mc.player.xOld;
         double d2 = Globals.mc.player.getZ() - Globals.mc.player.zOld;
         this.lastSpeed = Math.sqrt(d * d + d2 * d2);
         if (!TickShift.INSTANCE.shifting && this.mode.getValue() == MovementMode.ENTITY) {
            List list;
            if (!(list = Globals.mc.level.getEntities(Globals.mc.player, Globals.mc.player.getBoundingBox().inflate(Mth.square(1.5)), a -> {
               if (a.isPushable() && Globals.mc.player.distanceTo(a) < 1.5) {
                  return true;
               } else {
                  return false;
               }
            })).isEmpty()) {
               double[] doubles = PlayerUtils.getDirectionalSpeed(list.size() * 0.08);
               double d3 = doubles[0];
               Globals.mc.player.addDeltaMovement(new Vec3(d3, 0.0, doubles[1]));
            }
         }
      }
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundMovePlayerPacket) {
         ServerboundMovePlayerPacket packet2 = (ServerboundMovePlayerPacket)packet;
         if (!paused && this.mode.getValue().equals(MovementMode.ON_GROUND) && this.stage == 3) {
            ((IMixinServerboundMovePlayerPacket)packet2).setY(packet2.getY(Globals.mc.player.getY()) + (this.hasBlockAboveHead(Globals.mc.player) ? 0.2 : 0.4));
         }
      }
   }

   public void applyStrafeMotion(PlayerInput playerInput, EventMove event, double d) {
      float f = playerInput.y();
      float f2 = playerInput.x();
      float f3 = Globals.mc.player.getYRot();
      if (f == 0.0F && f2 == 0.0F) {
         event.setMotion(new Vec3(0.0, event.getMotion().y(), 0.0));
      } else {
         float f4;
         label40: {
            if (f != 0.0F) {
               float f5;
               if (f2 >= 1.0F) {
                  f3 += f > 0.0F ? -45.0F : 45.0F;
                  f2 = 0.0F;
                  f5 = f;
               } else {
                  if (f2 <= -1.0F) {
                     f3 += f > 0.0F ? 45.0F : -45.0F;
                     f2 = 0.0F;
                  }

                  f5 = f;
               }

               if (f5 > 0.0F) {
                  f = 1.0F;
                  f4 = f3;
                  break label40;
               }

               if (f < 0.0F) {
                  f = -1.0F;
               }
            }

            f4 = f3;
         }

         double d2 = Math.cos(Math.toRadians(f4 + 90.0F));
         double d3 = Math.sin(Math.toRadians(f3 + 90.0F));
         double d4 = f * d * d2 + f2 * d * d3;
         double d5 = f * d * d3 - f2 * d * d2;
         event.setMotion(new Vec3(d4, event.getMotion().y(), d5));
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      if (receive.getPacket() instanceof ClientboundPlayerPositionPacket
         && (this.mode.getValue().equals(MovementMode.ON_GROUND) || this.mode.getValue().equals(MovementMode.STRAFE))) {
         this.setbackTicks = 6;
         Speed speed2;
         if (this.mode.getValue().equals(MovementMode.ON_GROUND)) {
            speed2 = this;
            this.stage = 2;
         } else {
            speed2 = this;
            this.stage = 1;
            this.alternateTick = false;
         }

         speed2.lastSpeed = 0.0;
         this.moveSpeed = this.getBaseMoveSpeed();
      }
   }

   @Override
   public void onDisable() {
      this.timerSpeed = 1.0F;
      paused = false;
      if (Globals.mc.player != null && (Boolean)this.autoSprint.getValue()) {
         Globals.mc.player.setSprinting(false);
      }
   }

   @Subscribe
   private void onMove(EventMove event) {
      Speed speed2 = null;
      PlayerInput text = PlayerUtils.getInput();
      if (!TickShift.INSTANCE.shifting) {
         if (!paused && !(PlayerUtils.getFallDistance() >= 4.0F)) {
            if (!Globals.mc.player.isFallFlying()) {
               if (!ElytraTweaks.INSTANCE.isToggled() || !(Boolean)ElytraTweaks.INSTANCE.fakeFlying.getValue() || !ElytraTweaks.INSTANCE.fakeFlyingActive) {
                  if ((Boolean)this.water.getValue() || !Globals.mc.player.isInWater() && !Globals.mc.player.isInLava()) {
                     if (this.setbackTicks > 0) {
                        this.setbackTicks--;
                     }

                     if ((Boolean)this.autoSprint.getValue() && ((IMixinLocalPlayer)Globals.mc.player).invokeCanStartSprinting()) {
                        Globals.mc.player.setSprinting(true);
                     }

                     switch ((MovementMode)this.mode.getValue()) {
                        case STRAFE:
                           Vec3 vec = event.getMotion();
                           double d = vec.y;
                           if ((Boolean)this.timer.getValue() && !(Boolean)this.strict.getValue()) {
                              this.timerSpeed = 1.08F;
                           }

                           if (MathUtils.round(Globals.mc.player.getY() - (int)Globals.mc.player.getY(), 3) == MathUtils.round(0.138, 3)) {
                              Globals.mc
                                 .player
                                 .setDeltaMovement(
                                    Globals.mc.player.getDeltaMovement().x,
                                    Globals.mc.player.getDeltaMovement().y - 1.0,
                                    Globals.mc.player.getDeltaMovement().z
                                 );
                              d -= 0.0931;
                           }

                           Speed speed3;
                           if (this.stage == 2 && text.hasHorizontalInput() && Globals.mc.player.verticalCollision) {
                              if (!Globals.mc.player.isInWater() && !Globals.mc.player.isInLava()) {
                                 Globals.mc.player.setDeltaMovement(Globals.mc.player.getDeltaMovement().x, 0.39936, Globals.mc.player.getDeltaMovement().z);
                                 d = 0.4;
                              }

                              boolean flag = !this.alternateTick;

                              label165: {
                                 this.alternateTick = flag;
                                 if ((Boolean)this.strict.getValue()) {
                                    if (this.alternateTick) {
                                       this.timerSpeed = 1.08F;
                                       speed2 = this;
                                       break label165;
                                    }

                                    this.timerSpeed = 1.0F;
                                 }

                                 speed2 = this;
                              }

                              speed2.moveSpeed = speed2.moveSpeed * (this.strict.getValue() ? (this.alternateTick ? 1.9 : 1.85) : (this.alternateTick ? 1.55 : 1.395));
                              speed3 = this;
                           } else {
                              if (this.stage == 3) {
                                 double d2 = 0.66 * (this.lastSpeed - this.getBaseMoveSpeed());
                                 this.moveSpeed = this.lastSpeed - d2;
                                 if ((Boolean)this.timer.getValue()) {
                                    this.timerSpeed = this.alternateTick ? (this.strict.getValue() ? 1.08F : 1.125F) : (this.strict.getValue() ? 1.05F : 1.0088F);
                                 }
                              } else {
                                 if (Globals.mc
                                       .level
                                       .getBlockCollisions(
                                          Globals.mc.player, Globals.mc.player.getBoundingBox().expandTowards(0.0, Globals.mc.player.getDeltaMovement().y, 0.0)
                                       )
                                       .iterator()
                                       .hasNext()
                                    || Globals.mc.player.verticalCollision) {
                                    this.stage = 1;
                                 }

                                 this.moveSpeed = this.lastSpeed - this.lastSpeed / 159.0;
                              }

                              speed3 = this;
                           }

                           speed3.moveSpeed = Math.max(this.moveSpeed, this.getBaseMoveSpeed()) * (this.strict.getValue() ? (this.alternateTick ? 0.983 : 0.975) : 1.0);
                           double[] doubles = PlayerUtils.getDirectionalSpeed(Globals.mc.player.getYRot(), this.moveSpeed);
                           double d3 = doubles[0];
                           event.setMotion(new Vec3(d3, d, doubles[1]));
                           this.stage++;
                           return;
                        case ON_GROUND:
                           if (!Globals.mc.player.horizontalCollision
                              && text.hasHorizontalInput()
                              && (!(Boolean)this.onGroundStrict.getValue() || this.hasBlockAboveHead(Globals.mc.player))) {
                              Speed speed4;
                              label149: {
                                 if (Globals.mc.player.onGround()) {
                                    if (this.stage == 2) {
                                       this.timerSpeed = 1.0F;
                                       Speed speed5;
                                       if (this.setbackTicks > 0) {
                                          this.moveSpeed = this.getBaseMoveSpeed();
                                          speed5 = this;
                                       } else {
                                          this.moveSpeed *= 2.149;
                                          speed5 = this;
                                       }

                                       speed5.stage = 3;
                                       speed4 = this;
                                       break label149;
                                    }

                                    if (this.stage == 3) {
                                       Speed speed6;
                                       if ((Boolean)this.timer.getValue()) {
                                          this.timerSpeed = Math.max(1.0F + new Random().nextFloat(), 1.2F);
                                          speed6 = this;
                                       } else {
                                          this.timerSpeed = 1.0F;
                                          speed6 = this;
                                       }

                                       speed6.stage = 2;
                                       double d4 = 0.66 * (this.lastSpeed - this.getBaseMoveSpeed());
                                       speed4 = this;
                                       this.moveSpeed = this.lastSpeed - d4;
                                       break label149;
                                    }
                                 } else {
                                    this.timerSpeed = 1.0F;
                                 }

                                 speed4 = this;
                              }

                              speed4.moveSpeed = Math.max(this.moveSpeed, this.getBaseMoveSpeed());
                              this.applyStrafeMotion(text, event, this.moveSpeed);
                              return;
                           }

                           this.timerSpeed = 1.0F;
                           return;
                        case GROUND_STRAFE:
                           if (!text.hasHorizontalInput()) {
                              event.setMotion(new Vec3(0.0, event.getMotion().y(), 0.0));
                              return;
                           }

                           if (!Globals.mc.player.horizontalCollision && !text.sneaking()) {
                              Speed speed7;
                              if (Globals.mc.player.onGround()) {
                                 Speed speed8;
                                 if (Globals.mc.player.tickCount % 2 == 0) {
                                    this.timerSpeed = 1.0F;
                                    speed8 = this;
                                    this.stage = 2;
                                 } else {
                                    Speed speed9;
                                    if ((Boolean)this.timer.getValue()) {
                                       this.timerSpeed = 1.2F;
                                       speed9 = this;
                                    } else {
                                       this.timerSpeed = 1.0F;
                                       speed9 = this;
                                    }

                                    speed9.stage = 3;
                                    speed8 = this;
                                 }

                                 speed8.moveSpeed = this.getBaseMoveSpeed();
                                 speed7 = this;
                              } else {
                                 speed7 = this;
                                 this.stage = 0;
                              }

                              speed7.moveSpeed = Math.max(this.moveSpeed, this.getBaseMoveSpeed());
                              this.applyStrafeMotion(text, event, this.moveSpeed);
                              return;
                           }
                           break;
                        case VANILLA:
                           this.applyStrafeMotion(text, event, this.speed.getValue() / 5.0F);
                           Globals.mc.player.setDeltaMovement(event.getMotion());
                     }
                  }
               }
            }
         }
      }
   }

   public Speed() {
      super("Speed", "Speeds up the player", ModuleCategory.MOVEMENT);
      this.setbackTicks = 0;
      this.alternateTick = false;
      this.timerSpeed = 1.0F;
      INSTANCE = this;
      this.registerSettings(this.mode, this.strict, this.onGroundStrict, this.speed, this.timer, this.autoSprint, this.water);
   }

   @Subscribe
   private void onTimerSpeed(EventTimerSpeed event) {
      if ((Boolean)this.timer.getValue()) {
         event.setSpeed(this.timerSpeed);
      }
   }

   @Override
   public void onEnable() {
      this.stage = 2;
      paused = false;
      this.lastSpeed = 0.0;
      this.moveSpeed = this.getBaseMoveSpeed();
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   private boolean hasBlockAboveHead(LocalPlayer player) {
      if (player == null) {
         return false;
      }

      BlockPos pos = player.blockPosition().above(2);
      return Globals.mc.level.getBlockState(pos).isFaceSturdy(Globals.mc.level, pos, Direction.DOWN);
   }
}
