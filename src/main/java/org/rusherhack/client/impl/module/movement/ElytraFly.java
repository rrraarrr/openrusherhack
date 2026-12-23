package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.impl.util.ElytraFlyHelper;
import org.rusherhack.client.impl.util.ElytraFlyPathHelper;
import org.rusherhack.client.impl.util.enums.ElytraFlightMode;
import org.rusherhack.client.impl.module.misc.AntiAFK;
import org.rusherhack.client.impl.module.misc.PingSpoof;
import org.rusherhack.client.impl.module.world.Avoid;

import java.util.Iterator;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinFireworkRocketEntity;
import org.rusherhack.client.api.accessors.entity.IMixinLivingEntity;
import org.rusherhack.client.api.accessors.packet.IMixinServerboundMovePlayerPacket;
import org.rusherhack.client.api.events.client.EventTimerSpeed;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.player.EventTravel;
import org.rusherhack.client.api.events.render.EventRenderEntity$State;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.InputBuilder;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput;
import org.rusherhack.client.api.utils.objects.PlayerInput$Builder;
import org.rusherhack.client.impl.events.game.EventPlayerIsUsingItem;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class ElytraFly extends ToggleableModule {
   public final BooleanSetting entities = new BooleanSetting("Entities", "Avoid colliding with entities", false);
   public final BooleanSetting zAlign = new BooleanSetting("ZAlign", false).setVisibility(() -> !(Boolean)this.axisAlign.getValue());
   private boolean climbing;
   public int flyTicks;
   public final NumberSetting<Integer> targetY = new NumberSetting<>("TargetY", "The minimum Y level to ascend to", 200, 100, 400);
   private final Timer timer = new Timer();
   public boolean obstaclePasserRunning;
   private final NumberSetting<Float> timer2 = new NumberSetting<>("Timer", 1.0F, 0.05F, 1.0F).incremental(0.05F);
   private final NumberSetting<Double> speed = new NumberSetting<>("Speed", 1.0, 0.1, 10.0).incremental(0.01);
   public final BooleanSetting highwayObstaclePasser = new BooleanSetting("HighwayObstaclePasser", "Uses baritone to pass obstacles that get in your way", false);
   private final NullSetting bounceSettings = new NullSetting("Bounce Settings").setVisibility(() -> this.mode2.getValue() == ElytraFlightMode.BOUNCE);
   private FireworkRocketEntity fireworkRocketEntity;
   private final BooleanSetting useForward = new BooleanSetting("UseForward", "Boost while holding forward", true).setVisibility(() -> !(Boolean)this.automatic.getValue());
   private final NullSetting controlSettings = new NullSetting("Control Settings").setVisibility(() -> this.mode2.getValue() == ElytraFlightMode.CONTROL);
   private final NumberSetting<Double> speed2 = new NumberSetting<>("Speed", 0.5, 0.1, 0.5).setVisibility(() -> this.mode.getValue().equals(ElytraFlyMode.MULTIPLIER)).incremental(0.01);
   private final BooleanSetting pitchSpoof = new BooleanSetting("PitchSpoof", "Fake your pitch while flying", true);
   public final NumberSetting<Float> numberSetting;
   private final BooleanSetting collisionCheck = new BooleanSetting("CollisionCheck", "Only boost when colliding against a wall", false);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", "Ticks to wait before applying boost", 0, 0, 100);
   private Input input;
   private final BooleanSetting packet = new BooleanSetting("Packet", "Prevent durability loss", false);
   public final NumberSetting<Double> distance = new NumberSetting<>("Distance", "The distance that baritone will travel to bypass the obstacle", 10.0, 1.0, 20.0).incremental(0.5);
   public int airPacketTicks;
   public final NumberSetting<Integer> maximumY = new NumberSetting<>("MaximumY", "The maximum Y level to ascend to", 300, 200, 500);
   private final NullSetting boostSettings = new NullSetting("Boost Settings").setVisibility(() -> this.mode2.getValue() == ElytraFlightMode.BOOST);
   private final BooleanSetting delay2 = new BooleanSetting("Delay", "Old bypass for 2b2t's anticheat (not needed anymore)", false);
   private final NumberSetting<Double> speedLimit = new NumberSetting<>("SpeedLimit", "Max speed for Grim", 105.0, 50.0, 250.0).setVisibility(() -> !this.mode.getValue().equals(ElytraFlyMode.MULTIPLIER)).incremental(0.1);
   public final BooleanSetting updatedNCP = new BooleanSetting("UpdatedNCP", "Increase speed after a rubberband", false);
   private final Timer timer3 = new Timer();
   public final BooleanSetting xAlign = new BooleanSetting("XAlign", false).setVisibility(() -> !(Boolean)this.axisAlign.getValue());
   public final NumberSetting<Double> distance2 = new NumberSetting<>("Distance", 3.0, 2.0, 5.0).incremental(0.1);
   private float spoofedYaw;
   private final BooleanSetting yawSpoof = new BooleanSetting("YawSpoof", "Fake your yaw while flying", false);
   private final NullSetting detectionSettings = new NullSetting("Detection Settings");
   private final ConcurrentLinkedQueue<Packet<?>> packetQueue;
   public final NumberSetting<Double> speed3 = new NumberSetting<>("Speed", 0.5, 0.1, 3.0).incremental(0.1);
   private final BooleanSetting booleanSetting;
   private double currentSpeed;
   private final NumberSetting<Float> pitch = new NumberSetting<>("Pitch", "Pitch to hold while a firework rocket is gaining altitude", -40.0F, -90.0F, 0.0F).incremental(1.0);
   private final BooleanSetting inFlight = new BooleanSetting("In Flight", "Only while in flight", false);
   public final NumberSetting<Integer> coord = new NumberSetting<>("Coord", 0, 0, 0);
   private final NullSetting fireworkSettings = new NullSetting("Firework Settings").setVisibility(() -> this.mode2.getValue() == ElytraFlightMode.FIREWORK);
   private final NumberSetting<Integer> altitude = new NumberSetting<>("Altitude", "The altitude PitchPilot will use fireworks to reach", 400, -64, 512);
   private final EnumSetting<ElytraFlyMode> mode = new EnumSetting<>("Mode", ElytraFlyMode.MULTIPLIER);
   private final NullSetting pitchPilotSettings = new NullSetting("PitchPilot Settings").setVisibility(() -> this.mode2.getValue() == ElytraFlightMode.PITCH_PILOT);
   private final BooleanSetting inventory = new BooleanSetting("Inventory", "Pulls fireworks from the inventory instead of just hotbar", true);
   private final NumberSetting<Integer> climbTicks = new NumberSetting<>("ClimbTicks", "Ticks to climb before diving", 60, 20, 200);
   private final BooleanSetting autoWalk = new BooleanSetting("AutoWalk", false);
   private final NumberSetting<Integer> diveTicks = new NumberSetting<>("DiveTicks", "Ticks to dive before climbing", 170, 20, 200);
   private final NumberSetting<Float> step = new NumberSetting<>("Step", "Maximum pitch adjustment per tick", 10.0F, 0.1F, 20.0F).incremental(0.1F);
   private final BooleanSetting control = new BooleanSetting("Control", "Only activate while looking down", false);
   private final Timer aimAscendTimer = new Timer();
   public final NumberSetting<Integer> level = new NumberSetting<>("Level", 120, 5, 128);
   public final NumberSetting<Double> speedLimit2 = new NumberSetting<>("SpeedLimit", "Maximum speed to reach in km/h", 190.0, 60.0, 300.0).incremental(1.0);
   public final EnumSetting<ElytraFlightMode> mode2 = new EnumSetting<>("Mode", ElytraFlightMode.CONTROL);
   private final BooleanSetting fireworks = new BooleanSetting("Fireworks", "Use firework rockets when PitchPilot is below altitude", false);
   private final BooleanSetting control2 = new BooleanSetting("Control", true);
   private final EnumSetting<ElytraFlyDelayMode> delayMode = new EnumSetting<>("DelayMode", ElytraFlyDelayMode.DYNAMIC);
   private final NumberSetting<Float> divePitch = new NumberSetting<>("DivePitch", "Pitch to hold when building speed", 40.0F, 25.0F, 40.0F).incremental(1.0);
   public final NumberSetting<Integer> coord2 = new NumberSetting<>("Coord", 0, 0, 0);
   public final NumberSetting<Double> width = new NumberSetting<>("Width", 0.75, 0.5, 3.0).incremental(0.1);
   private final BindSetting pause = new BindSetting("Pause", NullKey.INSTANCE);
   private final NumberSetting<Float> climbPitch = new NumberSetting<>("ClimbPitch", "Pitch to hold when converting speed into height", -40.0F, -60.0F, -35.0F).incremental(1.0);
   private float pitchPilotPitch;
   private final BooleanSetting autoRestart = new BooleanSetting("AutoRestart", false);
   public final BooleanSetting constant = new BooleanSetting("Constant", "Boost constantly", false);
   private boolean pendingJump;
   private final BooleanSetting takeOff = new BooleanSetting("TakeOff", "Automatically take off when you jump", true).setVisibility(() -> this.mode2.getValue() != ElytraFlightMode.PACKET);
   private int phaseTicks;
   private final BooleanSetting inventory2 = new BooleanSetting("Inventory", "Pulls fireworks from the inventory instead of just hotbar", true);
   private final BooleanSetting automatic = new BooleanSetting("Automatic", true);
   private final BooleanSetting descending = new BooleanSetting("Descending", "Only activate when you are falling back down; Useful for 1.12.2 servers", true);
   private final BooleanSetting onGround = new BooleanSetting("OnGround", true);
   private final EnumSetting<ElytraFlyAscend> ascend = new EnumSetting<>("Ascend", ElytraFlyAscend.JUMP);
   private final BooleanSetting pitchCheck = new BooleanSetting("PitchCheck", "Only boost while looking down", true).setVisibility(() -> !(Boolean)this.automatic.getValue());
   private final ConcurrentLinkedQueue<Long> longQueue;
   public final NumberSetting<Float> pitch2 = new NumberSetting<>("Pitch", 75.0F, 0.0F, 90.0F).incremental(1.0);
   private final NullSetting packetSettings = new NullSetting("Packet Settings").setVisibility(() -> this.mode2.getValue() == ElytraFlightMode.PACKET);
   private boolean shouldTakeOff;
   private final NumberSetting<Integer> staticDelay = new NumberSetting<>("StaticDelay", 30, 10, 52).setVisibility(() -> this.delayMode.getValue().equals(ElytraFlyDelayMode.STATIC));
   public final NumberSetting<Float> emergeSpeed = new NumberSetting<>("EmergeSpeed", "Speed required to start ascending in km/h", 140.0F, 10.0F, 140.0F).incremental(0.5);
   private final BooleanSetting useTimer = new BooleanSetting("UseTimer", true);
   private final NumberSetting<Double> speed4 = new NumberSetting<>("Speed", 1.0, 0.1, 10.0).incremental(0.1);
   private final BooleanSetting autoJump = new BooleanSetting("AutoJump", true);
   private final ElytraFlyHelper elytraFlyHelper;
   private final BooleanSetting autoRedeploy = new BooleanSetting("AutoRedeploy", "Automatically redeploy into elytra if the server un-deploys you", true).setVisibility(() -> this.mode2.getValue() != ElytraFlightMode.PACKET);
   public static ElytraFly INSTANCE;
   private final NumberSetting<Double> verticalSpeed = new NumberSetting<>("VerticalSpeed", 1.0, 0.1, 10.0).incremental(0.1);
   public final NumberSetting<Double> height = new NumberSetting<>("Height", 3.0, 2.0, 3.0).incremental(0.5);
   private float timerSpeed;
   private final BooleanSetting strict = new BooleanSetting("Strict", true);
   public final BooleanSetting axisAlign = new BooleanSetting("AxisAlign", "Attempts to align with the main 8 axis highways", false);
   public boolean bounceActive;
   public final NumberSetting<Integer> boostTicks = new NumberSetting<>("BoostTicks", "Number of ticks to boost for", 50, 0, 60);
   public Timer timer4 = new Timer();
   public int rubberbandCooldown;
   private final BooleanSetting pauseInLiquids = new BooleanSetting("PauseInLiquids", true).setVisibility(() -> this.mode2.getValue() != ElytraFlightMode.OFF && this.mode2.getValue() != ElytraFlightMode.BOUNCE);
   private int antiAfkTicks;
   private final BooleanSetting antiAFK = new BooleanSetting("AntiAFK", false);
   private final BooleanSetting boost = new BooleanSetting("Boost", "Fly faster while bouncing", false);
   private boolean leftGround;
   private final NumberSetting<Double> glideSpeed = new NumberSetting<>("GlideSpeed", 0.0, 0.0, 0.1);
   public boolean queueingPackets;
   public final BooleanSetting yAlign = new BooleanSetting("YAlign", false);
   private final NumberSetting<Float> offset = new NumberSetting<>("Offset", 0.0F, -1.0F, 1.0F).incremental(0.5);
   public final BooleanSetting stabilize = new BooleanSetting("Stabilize", "Hold glide while above TargetY", false);
   public int restartCooldown;
   public final NumberSetting<Float> numberSetting2;
   public final BooleanSetting roundYaw = new BooleanSetting("RoundYaw", "Round the player's yaw to the nearest axis when determining the direction", false);
   private static final long j = 5000L;

   private boolean shouldPitchSpoof() {
      if (!(Boolean)this.pitchSpoof.getValue()) {
         return false;
      }

      if ((Boolean)this.control.getValue() && Globals.mc.player.getXRot() < 0.0F) {
         return false;
      }

      boolean flag = !(!ItemUtils.isGlideable(Globals.mc.player.getItemBySlot(EquipmentSlot.CHEST)) && (!(Boolean)ElytraTweaks.INSTANCE.fakeFlying.getValue() || !ElytraTweaks.INSTANCE.fakeFlyingActive));

      if (!flag) {
         return false;
      }

      double d;
      if ((d = this.getDistanceToGround(true)) > 4.0) {
         this.leftGround = true;
      }

      if (this.timer4.passed(500.0) && d <= 4.0 && !this.leftGround) {
         return true;
      } else {
         return false;
      }
   }

   public double getDistanceToGround(boolean flag) {
      AABB box = Globals.mc.player.getBoundingBox();
      Vec3[] vec3s = new Vec3[]{new Vec3(box.minX, box.minY, box.minZ), null, null, null, null};
      vec3s[1] = new Vec3(box.maxX, box.minY, box.minZ);
      vec3s[2] = new Vec3(box.maxX, box.minY, box.maxZ);
      vec3s[3] = new Vec3(box.minX, box.minY, box.maxZ);
      vec3s[4] = Globals.mc.player.position();
      double d = 999.0;
      int n = vec3s.length;

      for (int i = 0; i < n; i++) {
         Vec3 vec = vec3s[i];
         BlockHitResult hit;
         double d2;
         if ((hit = RaycastHelper.clip(new ClipContext(vec, vec.subtract(0.0, 5.0, 0.0), Block.COLLIDER, flag ? Fluid.NONE : Fluid.ANY, Globals.mc.player)))
                  .getType()
               == Type.BLOCK
            && (d2 = hit.getLocation().distanceTo(vec)) < d) {
            d = d2;
         }
      }

      return d;
   }

   @Subscribe(stage = Stage.PRE)
   private void onUpdatePre(EventUpdate event) {
      if (Globals.mc.player != null
         && Globals.mc.level != null
         && (Globals.mc.player.isFallFlying() || this.mode2.getValue().equals(ElytraFlightMode.BOUNCE) && this.bounceActive)) {
         this.flyTicks++;
         if (this.fireworkRocketEntity != null) {
            this.fireworkRocketEntity.discard();
            return;
         }
      } else {
         this.flyTicks = 0;
         this.fireworkRocketEntity = null;
      }
   }

   @Subscribe(stage = Stage.ALL)
   private void onMove(EventMove event) {
      boolean flag;
      ElytraFly elytraFly;
      if ((!this.mode2.getValue().equals(ElytraFlightMode.PACKET) || !(Boolean)this.onGround.getValue())
         && (!this.mode2.getValue().equals(ElytraFlightMode.BOUNCE) || !(Boolean)this.boost.getValue())) {
         flag = false;
         elytraFly = this;
      } else {
         flag = true;
         elytraFly = this;
      }

      boolean flag2 = !(!elytraFly.pauseInLiquids.isHidden() && (Boolean)this.pauseInLiquids.getValue());

      boolean flag3 = ElytraTweaks.INSTANCE.isToggled() && (Boolean)ElytraTweaks.INSTANCE.fakeFlying.getValue();

      if (!canStartFlying(flag, flag2, flag3, false)) {
         this.phaseTicks = 0;
         this.queueingPackets = false;
         this.timerSpeed = 1.0F;
      } else {
         if (ElytraTweaks.INSTANCE.isToggled() && (Boolean)ElytraTweaks.INSTANCE.fakeFlying.getValue()) {
            flag = true;
            flag3 = true;
         } else {
            flag = false;
         }

         boolean flag4 = flag;
         if (!event.getStage().equals(Stage.PRE)) {
            if (this.mode2.getValue().equals(ElytraFlightMode.PACKET) && (!Globals.mc.player.onGround() || (Boolean)this.onGround.getValue()) && this.restartCooldown <= 0 && !flag4
               )
             {
               Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_FALL_FLYING));
               Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_FALL_FLYING));
            }
         } else {
            boolean flag5;
            ElytraFly elytraFly2;
            label247: {
               PlayerInput text = PlayerUtils.getInput();
               Vec3 vec = event.getMotion();
               flag5 = false;
               EventMove event2;
               EventMove event3;
               switch (this.mode2.getValue().ordinal()) {
                  case 0:
                     if (!Globals.mc.player.isFallFlying()) {
                        flag5 = true;
                        elytraFly2 = this;
                     } else {
                        boolean flag6;
                        boolean flag7;
                        boolean flag8;
                        label292: {
                           flag6 = text.hasHorizontalInput();
                           flag7 = text.jumping();
                           flag8 = text.sneaking();
                           if (this.ascend.getValue().equals(ElytraFlyAscend.AIM)) {
                              if (flag7 || Globals.mc.player.getXRot() < 0.0F && flag6) {
                                 if (flag7) {
                                    flag6 = true;
                                 }

                                 if (!this.aimAscendTimer.passed(flag7 ? 1600.0 : 900.0)) {
                                    elytraFly2 = this;
                                    break label247;
                                 }

                                 this.aimAscendTimer.reset();
                                 event3 = event;
                                 break label292;
                              }

                              this.aimAscendTimer.setTime(0L);
                           }

                           event3 = event;
                        }

                        event3.setMotion(Vec3.ZERO);
                        double d = this.applyAcceleration(text, this.speed.getValue()) * 1.7;
                        double value = this.verticalSpeed.getValue();
                        if (this.ascend.getValue().equals(ElytraFlyAscend.JUMP) && flag7) {
                           flag = flag6;
                           event.setY(value);
                        } else if (flag8) {
                           event.setY(-value - 0.01);
                           flag = flag6;
                        } else {
                           event.setY(-this.glideSpeed.getValue());
                           flag = flag6;
                        }

                        if (!flag) {
                           Globals.mc.player.setDeltaMovement(event.getMotion());
                           elytraFly2 = this;
                        } else {
                           double[] doubles = PlayerUtils.getDirectionalSpeed(d);
                           elytraFly2 = this;
                           event.setX(doubles[0]);
                           event.setZ(doubles[1]);
                           Globals.mc.player.setDeltaMovement(event.getMotion());
                        }
                     }
                     break label247;
                  case 1:
                     if (!Globals.mc.player.isFallFlying()) {
                        flag5 = true;
                        elytraFly2 = this;
                        break label247;
                     }

                     boolean flag9 = this.hasAttachedFirework();
                     this.debug(System.currentTimeMillis() + " boosted: " + flag9);
                     if ((Boolean)this.control2.getValue()) {
                        if ((Boolean)this.strict.getValue()) {
                           elytraFly2 = this;
                           break label247;
                        }

                        if (flag9 && !text.jumping() && !text.sneaking()) {
                           if (!text.hasHorizontalInput()) {
                              event.setMotion(Vec3.ZERO);
                           } else {
                              event.setY(0.0);
                           }
                        }
                     }
                     break;
                  case 2:
                     if (!Globals.mc.player.isFallFlying()) {
                        flag5 = true;
                        elytraFly2 = this;
                        this.elytraFlyHelper.reset(true);
                     } else {
                        if (Globals.mc.player.onGround()) {
                           this.elytraFlyHelper.reset(true);
                        }

                        if (((IKey)this.pause.getValue()).isKeyDown()) {
                           elytraFly2 = this;
                           event.setMotion(Vec3.ZERO);
                           Globals.mc.player.setDeltaMovement(Vec3.ZERO);
                        } else if ((Boolean)this.automatic.getValue()) {
                           elytraFly2 = this;
                        } else {
                           this.elytraFlyHelper.reset(true);
                           if ((Boolean)this.pitchCheck.getValue() && Globals.mc.player.getXRot() < 0.0F) {
                              elytraFly2 = this;
                           } else {
                              if (!text.jumping() && (!text.forward() || !(Boolean)this.useForward.getValue())) {
                                 flag = false;
                              } else {
                                 flag = true;
                                 flag3 = true;
                              }

                              boolean flag10 = flag;
                              if (!flag10) {
                                 elytraFly2 = this;
                              } else {
                                 float f = (float)Math.toRadians(Globals.mc.player.getYRot());
                                 double d2 = this.applyAcceleration(text, this.speed3.getValue());
                                 double d3 = Math.sin(f) * d2 / 20.0;
                                 double d4 = Math.cos(f) * d2 / 20.0;
                                 double d5 = 0.0;
                                 event.setMotion(event.getMotion().add(-d3, -d5, d4));
                                 if ((Boolean)this.updatedNCP.getValue()) {
                                    if (Math.abs(event.getX() * 20.0) * 3.6 > this.speedLimit2.getValue()) {
                                       event.setX(event.getX() * 0.9);
                                    }

                                    if (Math.abs(event.getY() * 20.0) * 3.6 > this.speedLimit2.getValue()) {
                                       event.setY(event.getY() * 0.9);
                                    }

                                    if (Math.abs(event.getZ() * 20.0) * 3.6 > this.speedLimit2.getValue()) {
                                       event.setZ(event.getZ() * 0.9);
                                    }
                                 }

                                 Globals.mc.player.setDeltaMovement(event.getMotion());
                                 elytraFly2 = this;
                              }
                           }
                        }
                     }
                     break label247;
                  case 3:
                     flag5 = false;
                     if (this.restartCooldown > 0) {
                        elytraFly2 = this;
                     } else {
                        Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_FALL_FLYING));
                        double value2 = this.speed4.getValue();
                        double d6 = Math.sqrt(vec.x * vec.x + vec.z * vec.z);
                        if ((Boolean)this.mode2.getValue().acceleration.getValue()
                           && Globals.mc.player.onGround()
                           && value2 < Speed.INSTANCE.getBaseMoveSpeed()
                           && d6 < Speed.INSTANCE.getBaseMoveSpeed()) {
                           value2 = d6;
                        }

                        double[] doubles2;
                        double[] doubles3 = doubles2 = PlayerUtils.getDirectionalSpeed(this.applyAcceleration(text, value2));
                        boolean flag11 = text.sneaking();
                        double d7 = doubles2[0];
                        double d8 = 0.0;
                        double d9 = doubles3[1];
                        if (flag11) {
                           d8 = -1.0;
                        }

                        label297: {
                           if ((Boolean)this.antiAFK.getValue() && !text.hasHorizontalInput()) {
                              this.antiAfkTicks++;
                              if (this.antiAfkTicks > 25) {
                                 double d10;
                                 d7 = (d10 = d7 + new Random().nextDouble() / 3.0) - new Random().nextDouble() / 3.0;
                                 double d11;
                                 d9 = (d11 = d9 + new Random().nextDouble() / 3.0) - new Random().nextDouble() / 3.0;
                                 event2 = event;
                                 break label297;
                              }
                           } else {
                              this.antiAfkTicks = 0;
                           }

                           event2 = event;
                        }

                        event2.setMotion(d7, d8, d9);
                        Globals.mc.player.setDeltaMovement(event.getMotion());
                        elytraFly2 = this;
                     }
                     break label247;
                  case 4:
                     if (Globals.mc.player.isFallFlying()) {
                        if (!(Boolean)this.boost.getValue()) {
                           elytraFly2 = this;
                           break label247;
                        }

                        if (this.flyTicks < this.delay.getValue()) {
                           elytraFly2 = this;
                           break label247;
                        }

                        if ((Boolean)this.collisionCheck.getValue() && !Globals.mc.player.horizontalCollision) {
                           elytraFly2 = this;
                           break label247;
                        }

                        if (!this.mode.getValue().equals(ElytraFlyMode.MULTIPLIER)) {
                           double d12 = Math.sqrt(event.getX() * event.getX() + event.getZ() * event.getZ()) * 20.0;
                           if (Globals.mc.player.onGround() && d12 < this.speedLimit.getValue()) {
                              if (this.mode.getValue().equals(ElytraFlyMode.GRIM3)) {
                                 event.setY(0.0);
                              }

                              Globals.mc.player.setDeltaMovement(event.getX(), 0.0, event.getZ());
                              elytraFly2 = this;
                              break label247;
                           }
                        } else if (this.bounceActive && !Globals.mc.player.isUsingItem() && !Globals.mc.options.keyUse.isDown()) {
                           if (!text.hasHorizontalInput()) {
                              elytraFly2 = this;
                           } else {
                              float f2 = (float)Math.toRadians(Globals.mc.player.getYRot());
                              double d13 = this.applyAcceleration(text, this.speed2.getValue());
                              double d14 = Math.sin(f2) * d13 / 20.0;
                              double d15 = Math.cos(f2) * d13 / 20.0;
                              elytraFly2 = this;
                              event.setMotion(event.getMotion().add(-d14, 0.0, d15));
                              Globals.mc.player.setDeltaMovement(event.getMotion());
                           }
                           break label247;
                        }
                     }
                     break;
                  case 5:
                     if (!Globals.mc.player.isFallFlying()) {
                        elytraFly2 = this;
                        this.phaseTicks = 0;
                        flag5 = true;
                        break label247;
                     }
                     break;
                  case 6:
                     flag5 = true;
               }

               elytraFly2 = this;
            }

            elytraFly2.shouldTakeOff = flag5;
         }
      }
   }

   private boolean shouldYawSpoof() {
      if ((Boolean)this.yawSpoof.getValue() && Globals.mc.player.isFallFlying()) {
         Vec3 vec = Globals.mc.player.getDeltaMovement();
         double d = Math.sqrt(vec.x * vec.x + vec.z * vec.z) * 20.0;
         if (this.getDistanceToGround(true) < 1.0) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Subscribe
   private void onInputTick(EventInputTick event) {
      boolean flag = Globals.mc.player.isFallFlying();
      if (!this.mode2.getValue().equals(ElytraFlightMode.BOUNCE)) {
         if (this.mode2.getValue().equals(ElytraFlightMode.CONTROL) && flag && this.ascend.getValue().equals(ElytraFlyAscend.AIM) && event.getInput().jump()) {
            PlayerInput$Builder text = event.getInput();
            text.forward(true);
         }
      } else {
         if ((Boolean)this.autoJump.getValue() && flag || this.pendingJump) {
            ((IMixinLivingEntity)Globals.mc.player).setNoJumpDelay(0);
            PlayerInput$Builder text2 = event.getInput();
            text2.jump(true);
            this.pendingJump = false;
         }

         boolean flag2 = (Boolean)this.inFlight.getValue();
         if ((Boolean)this.autoWalk.getValue() && (!flag2 || flag)) {
            PlayerInput$Builder text3 = event.getInput();
            text3.forward(true);
            return;
         }
      }
   }

   private boolean tryTakeOff() {
      boolean flag = !(!(Boolean)this.autoRedeploy.getValue() || this.timer4.passed(300.0) && this.mode2.getValue() != ElytraFlightMode.BOOST);

      if (!Globals.mc.options.keyJump.isDown() && !flag) {
         return false;
      } else if (Globals.mc.player.getAbilities().flying) {
         return false;
      } else if ((Boolean)this.descending.getValue() && Globals.mc.player.getDeltaMovement().y >= 0.0 && !flag) {
         return false;
      } else {
         this.timerSpeed = this.timer2.getValue();
         if (Globals.mc.player.tryToStartFallFlying()) {
            Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_FALL_FLYING));
            return true;
         } else {
            return false;
         }
      }
   }

   public void debug(String str) {
      if ((Boolean)this.booleanSetting.getValue()) {
         ChatUtils.print(str);
      }
   }

   @Subscribe(stage = Stage.POST, priority = -100)
   private void onVelocityPacket(EventPacket$Receive receive) {
      Packet packet2;
      boolean flag = (packet2 = receive.getPacket()) instanceof ClientboundSetEntityMotionPacket
         && ((ClientboundSetEntityMotionPacket)packet2).getId() == Globals.mc.player.getId()
         && !receive.isCancelled();

      if (flag && this.mode2.getValue().equals(ElytraFlightMode.BOUNCE) && (Boolean)this.autoRedeploy.getValue()) {
         this.rubberbandCooldown = 20;
         this.debug("oldgrimrubber");
      }
   }

   @Subscribe
   private void onEntityRemove(EventEntity$Remove remove) {
      Entity entity;
      if (this.mode2.getValue().equals(ElytraFlightMode.FIREWORK) && (entity = remove.getEntity()) instanceof FireworkRocketEntity) {
         FireworkRocketEntity fireworkRocketEntity2 = (FireworkRocketEntity)entity;
         IMixinFireworkRocketEntity fireworkRocketEntity3;
         if (this.delayMode.getValue().equals(ElytraFlyDelayMode.DYNAMIC)
            && (fireworkRocketEntity3 = (IMixinFireworkRocketEntity)fireworkRocketEntity2).getAttachedEntity() != null
            && fireworkRocketEntity3.getAttachedEntity().equals(Globals.mc.player)
            && this.useFirework((Boolean)this.inventory2.getValue())) {
         }
      }
   }

   @Override
   public boolean isListening() {
      if (!this.obstaclePasserRunning && super.isListening()) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public String getMetadata() {
      return this.mode2.getDisplayValue();
   }

   private void updatePitchPilot() {
      float f = this.getTargetPitchPilotPitch();
      float value = this.step.getValue();
      if (this.pitchPilotPitch < f) {
         this.pitchPilotPitch = Math.min(this.pitchPilotPitch + value, f);
      } else if (this.pitchPilotPitch > f) {
         this.pitchPilotPitch = Math.max(this.pitchPilotPitch - value, f);
      }

      Globals.mc.player.setXRot(this.pitchPilotPitch);
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      boolean flag = !(!ItemUtils.isGlideable(Globals.mc.player.getItemBySlot(EquipmentSlot.CHEST)) && (!(Boolean)ElytraTweaks.INSTANCE.fakeFlying.getValue() || !ElytraTweaks.INSTANCE.fakeFlyingActive));

      boolean flag2 = flag;
      Long l;
      if ((l = this.longQueue.peek()) != null && System.currentTimeMillis() - l > j) {
         this.longQueue.poll();
      }

      if (!flag2) {
         this.timerSpeed = 1.0F;
      } else {
         if (this.shouldTakeOff && !Globals.mc.player.isFallFlying() && (Boolean)this.takeOff.getValue() && this.mode2.getValue() != ElytraFlightMode.PACKET) {
            if (!(Boolean)this.takeOff.getValue() && !(Boolean)this.autoRedeploy.getValue()) {
               flag = false;
            } else {
               flag = true;
            }

            boolean flag3 = flag;
            if (!flag3 || !canStartFlying(false, false, false, false)) {
               this.timerSpeed = 1.0F;
            } else if (this.tryTakeOff()) {
               ElytraFly elytraFly;
               if (this.mode2.getValue().equals(ElytraFlightMode.FIREWORK)) {
                  this.useFirework((Boolean)this.inventory2.getValue());
                  elytraFly = this;
               } else {
                  if (this.mode2.getValue().equals(ElytraFlightMode.PITCH_PILOT) && this.shouldFireworkClimb()) {
                     this.useFirework((Boolean)this.inventory.getValue());
                  }

                  elytraFly = this;
               }

               elytraFly.debug("take off");
            }
         } else {
            this.timerSpeed = 1.0F;
         }

         this.shouldTakeOff = false;
         switch ((ElytraFlightMode)this.mode2.getValue()) {
            case FIREWORK:
               if (!Globals.mc.player.isFallFlying()) {
                  return;
               }

               ElytraFly elytraFly2;
               switch ((ElytraFlyDelayMode)this.delayMode.getValue()) {
                  case DYNAMIC:
                     if (this.hasAttachedFirework()) {
                        return;
                     }

                     elytraFly2 = this;
                     break;
                  case STATIC:
                     if (!this.timer.ticksPassed(this.staticDelay.getValue())) {
                        return;
                     }

                     elytraFly2 = this;
                     break;
                  default:
                     throw new MatchException(null, null);
               }

               if (elytraFly2.useFirework((Boolean)this.inventory2.getValue())) {
                  this.timer.reset();
                  return;
               }
            case BOOST:
            case PACKET:
            default:
               break;
            case BOUNCE:
               this.debug(this.shouldPitchSpoof() + " " + this.rubberbandCooldown + " " + this.timer4.getTime());
               if (this.rubberbandCooldown > 0) {
                  return;
               }

               if (this.bounceActive) {
                  Globals.mc.player.setSprinting(true);
               }

               if (!Globals.mc.player.isFallFlying() && (Boolean)this.autoRedeploy.getValue()) {
                  if (Globals.mc.player.onGround() && this.timer4.passed(500.0)) {
                     this.timer4.reset();
                     this.pendingJump = true;
                     this.queueingPackets = false;
                     this.airPacketTicks = 20;
                  } else if (Globals.mc.player.getDeltaMovement().y < 0.0 && Globals.mc.player.tryToStartFallFlying()) {
                     Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_FALL_FLYING));
                  }
               }

               if (Globals.mc.player.onGround()) {
                  this.leftGround = false;
                  return;
               }
               break;
            case PITCH_PILOT:
               if (Globals.mc.player.isFallFlying()) {
                  this.updatePitchPilot();
                  if (this.shouldFireworkClimb()) {
                     this.useFirework((Boolean)this.inventory.getValue());
                  }
               }
         }
      }
   }

   @Subscribe(stage = Stage.ALL)
   private void onPlayerIsUsingItem(EventPlayerIsUsingItem event) {
      if (event.getStage().equals(Stage.ON) && this.mode2.getValue().equals(ElytraFlightMode.BOUNCE)) {
         if (this.bounceActive && !event.isUsingItem() && this.rubberbandCooldown <= 0) {
            if (canStartFlying(true, false, false, true)) {
               Globals.mc.player.startFallFlying();
               if (!Globals.mc.isLocalServer()) {
                  if ((Boolean)this.packet.getValue()) {
                     Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_FALL_FLYING));
                  }

                  Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_FALL_FLYING));
               }
            }
         }

         this.bounceActive = event.isUsingItem();
      } else {
         if (!Globals.mc.player.onGround() && this.mode2.getValue().equals(ElytraFlightMode.PACKET)) {
            event.setCancelled(true);
         }
      }
   }

   @Subscribe(stage = Stage.ALL)
   private void onPacketSend(EventPacket$Send send) {
      Packet packet2;
      if ((packet2 = send.getPacket()) instanceof ServerboundPlayerCommandPacket && ((ServerboundPlayerCommandPacket)packet2).getAction() == Action.START_FALL_FLYING
         )
       {
         if (send.getStage().equals(Stage.PRE)) {
            Input input2;
            if ((input2 = ServerState.serverState.getInput()).jump()) {
               InputBuilder inputBuilder;
               (inputBuilder = new InputBuilder(ServerState.serverState.getInput())).jump(false);
               Globals.mc.player.connection.send(new ServerboundPlayerInputPacket(inputBuilder.build()));
               this.input = input2;
               return;
            }
         } else if (this.input != null) {
            Globals.mc.player.connection.send(new ServerboundPlayerInputPacket(this.input));
            this.input = null;
         }
      }
   }

   @Subscribe
   private void onTravel(EventTravel event) {
      if (Globals.mc.player.isFallFlying()) {
         PlayerInput text = PlayerUtils.getInput();
         switch (this.mode2.getValue().ordinal()) {
            case 0:
               if (this.ascend.getValue().equals(ElytraFlyAscend.AIM) && text.jumping() && !this.aimAscendTimer.passed(1600.0)) {
                  event.setPitch(-70.0F);
                  return;
               }
               break;
            case 1:
               if ((Boolean)this.control2.getValue()) {
                  event.setPitch(this.computeControlPitch(text, Globals.mc.player.getXRot()));
                  event.setYaw(this.computeControlYaw(text, Globals.mc.player.getYRot()));
                  return;
               }
               break;
            case 2:
               if ((Boolean)this.automatic.getValue()) {
                  event.setPitch(this.elytraFlyHelper.getCurrentPitch());
                  return;
               }
            case 3:
            default:
               break;
            case 4:
               if (this.shouldPitchSpoof()) {
                  event.setPitch(this.pitch2.getValue());
               }

               if (this.shouldYawSpoof()) {
                  event.setYaw(event.getYaw() + (Globals.mc.player.horizontalCollision ? this.offset.getValue() / 2.0F : this.offset.getValue()));
                  return;
               }
               break;
            case 5:
               event.setPitch(this.pitchPilotPitch);
         }
      }
   }

   @Override
   public void onEnable() {
      this.flyTicks = 0;
      this.currentSpeed = 0.0;
      this.elytraFlyHelper.reset(false);
      this.pitchPilotPitch = Globals.mc.player != null ? Globals.mc.player.getXRot() : 0.0F;
      this.climbing = false;
      this.phaseTicks = 0;
      this.shouldTakeOff = false;
      this.restartCooldown = 0;
      this.longQueue.clear();
      this.timer.reset();
      this.fireworkRocketEntity = null;
   }

   private boolean shouldFireworkClimb() {
      if ((Boolean)this.fireworks.getValue() && Globals.mc.player.isFallFlying() && Globals.mc.player.getY() < this.altitude.getValue().intValue() && !this.hasAttachedFirework()
         )
       {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (this.rubberbandCooldown > 0) {
         this.rubberbandCooldown--;
      }

      if (this.restartCooldown > 0) {
         this.restartCooldown--;
      }

      if (Globals.mc.player.isFallFlying()) {
         PlayerInput text = PlayerUtils.getInput();
         switch (this.mode2.getValue().ordinal()) {
            case 0:
               if (this.ascend.getValue().equals(ElytraFlyAscend.AIM) && text.jumping() && !this.aimAscendTimer.passed(1600.0)) {
                  event.setPitch(-70.0F);
                  return;
               }
               break;
            case 1:
               if ((Boolean)this.control2.getValue()) {
                  event.setPitch(this.computeControlPitch(text, Globals.mc.player.getXRot()));
                  event.setYaw(this.computeControlYaw(text, Globals.mc.player.getYRot()));
                  return;
               }
               break;
            case 2:
               if ((Boolean)this.automatic.getValue()) {
                  this.elytraFlyHelper.update(Globals.mc.player);
                  event.setPitch(this.elytraFlyHelper.getCurrentPitch());
                  return;
               }
            case 3:
            default:
               break;
            case 4:
               if (this.shouldPitchSpoof()) {
                  event.setPitch(this.pitch2.getValue());
               }

               if (this.shouldYawSpoof()) {
                  event.setYaw(this.spoofedYaw = event.getYaw() + (Globals.mc.player.horizontalCollision ? this.offset.getValue() / 2.0F : this.offset.getValue()));
                  return;
               }
               break;
            case 5:
               event.setPitch(this.pitchPilotPitch);
         }
      }
   }

   @Subscribe
   private void onTimerSpeed(EventTimerSpeed event) {
      if ((Boolean)this.useTimer.getValue()) {
         event.setSpeed(this.timerSpeed);
      }
   }

   public void flushPacketQueue() {

      Packet packet2;
      for (ElytraFly elytraFly = this; (packet2 = elytraFly.packetQueue.poll()) != null; elytraFly = this) {
         PingSpoof.sendPacketImmediate(packet2);
         this.debug("sent queued packet " + packet2.getClass().getSimpleName());
      }
   }

   private float getTargetPitchPilotPitch() {
      if ((Boolean)this.fireworks.getValue() && this.hasAttachedFirework()) {
         this.climbing = true;
         this.phaseTicks = 0;
         return this.pitch.getValue();
      }

      this.phaseTicks++;
      ElytraFly elytraFly;
      if (this.climbing && this.phaseTicks >= this.climbTicks.getValue()) {
         this.climbing = false;
         this.phaseTicks = 0;
         this.debug("DIVING AT Y LEVEL " + Globals.mc.player.getY());
         elytraFly = this;
      } else {
         if (!this.climbing && this.phaseTicks >= this.diveTicks.getValue()) {
            int n = 3 ^ 3;
            this.climbing = true;
            this.phaseTicks = n;
            this.debug("CLIMBING AT Y LEVEL " + Globals.mc.player.getY());
         }

         elytraFly = this;
      }

      if (elytraFly.climbing) {
         if (Globals.mc.player.getDeltaMovement().y < 0.2 && this.phaseTicks >= 20) {
         }

         return this.climbPitch.getValue();
      } else {
         return this.divePitch.getValue();
      }
   }

   public ElytraFly() {
      super("ElytraFly", "Fly easier with elytras", ModuleCategory.MOVEMENT);
      NumberSetting setting = new NumberSetting<>("EmergePitch", -40.0F, -90.0F, 90.0F).incremental(1.0);
      this.numberSetting2 = setting.setHidden(true);
      NumberSetting setting2 = new NumberSetting<>("GainPitch", 40.0F, -90.0F, 90.0F).incremental(1.0);
      this.numberSetting = setting2.setHidden(true);
      BooleanSetting setting3 = new BooleanSetting("Debug", false);
      this.booleanSetting = setting3.setHidden(true);
      this.flyTicks = 0;
      this.timerSpeed = 1.0F;
      this.obstaclePasserRunning = false;
      this.shouldTakeOff = false;
      this.currentSpeed = 0.0;
      this.longQueue = new ConcurrentLinkedQueue<>();
      this.fireworkRocketEntity = null;
      this.elytraFlyHelper = new ElytraFlyHelper(this);
      this.pitchPilotPitch = 0.0F;
      this.climbing = false;
      this.phaseTicks = 0;
      this.antiAfkTicks = 0;
      this.restartCooldown = 0;
      this.bounceActive = false;
      this.rubberbandCooldown = 0;
      this.pendingJump = false;
      this.queueingPackets = false;
      this.airPacketTicks = 0;
      this.packetQueue = new ConcurrentLinkedQueue<>();
      this.spoofedYaw = Float.MIN_VALUE;
      this.input = null;
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "isObstaclePasserRunning", () -> {
         boolean flag = this.isToggled() && this.obstaclePasserRunning;

         return flag;
      });
      this.takeOff.addSubSettings(this.descending, this.timer2);
      this.automatic.addSubSettings(this.boostTicks, this.targetY, this.maximumY, this.emergeSpeed, this.constant, this.stabilize, this.numberSetting2, this.numberSetting);
      this.boostSettings.addSubSettings(ElytraFlightMode.BOOST.acceleration, this.automatic, this.speed3, this.speedLimit2, this.updatedNCP, this.pitchCheck, this.useForward, this.pause);
      this.controlSettings.addSubSettings(ElytraFlightMode.CONTROL.acceleration, this.speed, this.verticalSpeed, this.ascend, this.glideSpeed);
      this.control2.addSubSettings(new Setting[]{this.strict});
      this.fireworkSettings.addSubSettings(this.control2, this.inventory2, this.delayMode, this.staticDelay);
      this.packetSettings.addSubSettings(ElytraFlightMode.PACKET.acceleration, this.speed4, this.onGround, this.autoRestart, this.antiAFK);
      this.fireworks.addSubSettings(this.altitude, this.inventory, this.pitch);
      this.pitchPilotSettings.addSubSettings(this.climbPitch, this.divePitch, this.climbTicks, this.diveTicks, this.step, this.fireworks);
      this.pitchSpoof.addSubSettings(this.pitch2, this.control);
      this.yawSpoof.addSubSettings(new Setting[]{this.offset});
      this.boost.addSubSettings(this.mode, this.speed2, this.speedLimit, this.delay, this.collisionCheck);
      this.autoWalk.addSubSettings(new Setting[]{this.inFlight});
      this.bounceSettings.addSubSettings(ElytraFlightMode.BOUNCE.acceleration, this.pitchSpoof, this.yawSpoof, this.packet, this.boost, this.delay2, this.autoJump, this.autoWalk);
      this.registerSettings(this.mode2, this.takeOff, this.autoRedeploy, this.pauseInLiquids, this.controlSettings, this.fireworkSettings, this.boostSettings, this.packetSettings, this.pitchPilotSettings, this.bounceSettings, this.booleanSetting);
      if (RusherHackClient.BARITONE_LOADED) {
         RusherHackClient.eventBus.subscribe(ElytraFlyPathHelper.elytraFlyPathHelper);
         this.xAlign.addSubSettings(new Setting[]{this.coord2});
         this.yAlign.addSubSettings(new Setting[]{this.level});
         this.zAlign.addSubSettings(new Setting[]{this.coord});
         this.detectionSettings.addSubSettings(this.roundYaw, this.entities, this.height, this.width, this.distance2);
         this.highwayObstaclePasser.addSubSettings(this.detectionSettings, this.distance, this.axisAlign, this.xAlign, this.yAlign, this.zAlign);
         this.registerSettings(new Setting[]{this.highwayObstaclePasser});
      }
   }

   public static boolean canStartFlying(boolean flag, boolean flag2, boolean flag3, boolean flag4) {
      ItemStack stack = Globals.mc.player.getItemBySlot(EquipmentSlot.CHEST);
      boolean flag5 = !(!flag && Globals.mc.player.onGround()
         || Globals.mc.player.isPassenger()
         || !flag4 && Globals.mc.player.onClimbable()
         || !flag2 && (Globals.mc.player.isInWater() || Globals.mc.player.isInLava()));

      boolean flag6 = !(!flag3 && !ItemUtils.isGlideable(stack));

      if (flag5 && flag6) {
         return true;
      } else {
         return false;
      }
   }

   private boolean hasAttachedFirework() {
      Iterator it = WorldUtils.getEntities().iterator();

      while (it.hasNext()) {
         Entity entity;
         if ((entity = (Entity)it.next()) instanceof FireworkRocketEntity
            && ((IMixinFireworkRocketEntity)(Object)entity).getAttachedEntity() != null
            && ((IMixinFireworkRocketEntity)(Object)entity).getAttachedEntity().equals(Globals.mc.player)) {
            return true;
         }
      }

      return false;
   }

   private boolean useFirework(boolean flag) {
      if (!this.timer3.passed(500.0)) {
         return false;
      }

      int n;
      if ((n = InventoryUtils.findItem(Items.FIREWORK_ROCKET, true, true)) == -1) {
         return false;
      }

      boolean flag2 = Globals.mc.player.getMainHandItem().is(Items.FIREWORK_ROCKET);
      boolean flag3 = Globals.mc.player.getOffhandItem().is(Items.FIREWORK_ROCKET);
      boolean flag4 = !flag2 && !flag3;

      if (flag4) {
         if (n < 36 && !flag) {
            return false;
         }

         InventoryUtils.swapSlots(n, InventoryUtils.getSelectedHotbarSlot());
      }

      Globals.mc.gameMode.useItem(Globals.mc.player, flag3 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
      if (flag4) {
         InventoryUtils.swapSlots(n, InventoryUtils.getSelectedHotbarSlot());
      }

      this.debug(System.currentTimeMillis() + " fire work!" + n);
      this.timer3.reset();
      return true;
   }

   private float computeControlYaw(PlayerInput playerInput, float f) {
      float f2 = playerInput.y();
      float f3 = playerInput.x();
      if (f2 != 0.0F) {
         float f4;
         if (f3 > 0.0F) {
            f += 90.0F * (f2 > 0.0F ? -0.5F : (f2 < 0.0F ? 0.5F : 0.0F));
            f4 = f2;
         } else {
            if (f3 < 0.0F) {
               f += -90.0F * (f2 > 0.0F ? -0.5F : (f2 < 0.0F ? 0.5F : 0.0F));
            }

            f4 = f2;
         }

         if (f4 < 0.0F) {
            float f5;
            return f5 = f + 180.0F;
         }
      } else {
         if (f3 > 0.0F) {
            float f6;
            return f6 = f - 90.0F;
         }

         if (f3 < 0.0F) {
            f += 90.0F;
         }
      }

      return f;
   }

   @Subscribe(priority = -1001)
   private void onPacketSend2(EventPacket$Send send) {
      Packet packet2;
      ServerboundMovePlayerPacket packet3;
      if ((packet2 = send.getPacket()) instanceof ServerboundMovePlayerPacket
         && (packet3 = (ServerboundMovePlayerPacket)packet2).hasRotation()
         && Globals.mc.player.isFallFlying()) {
         if (this.mode2.getValue().equals(ElytraFlightMode.FIREWORK) && (Boolean)this.control2.getValue()) {
            PlayerInput text = PlayerUtils.getInput();
            ((IMixinServerboundMovePlayerPacket)packet3).setPitch(this.computeControlPitch(text, Globals.mc.player.getXRot()));
            ((IMixinServerboundMovePlayerPacket)packet3).setYaw(this.computeControlYaw(text, Globals.mc.player.getYRot()));
         }

         if (this.mode2.getValue().equals(ElytraFlightMode.PITCH_PILOT)) {
            ((IMixinServerboundMovePlayerPacket)packet3).setPitch(this.pitchPilotPitch);
         }

         if (this.mode2.getValue().equals(ElytraFlightMode.BOUNCE)) {
            if (this.shouldPitchSpoof()) {
               ((IMixinServerboundMovePlayerPacket)packet3).setPitch(this.pitch2.getValue());
            }

            if (this.shouldYawSpoof() && this.spoofedYaw != Float.MIN_VALUE) {
               ((IMixinServerboundMovePlayerPacket)packet3).setYaw(this.spoofedYaw);
               this.spoofedYaw = Float.MIN_VALUE;
            }
         }
      }

      ElytraFly elytraFly;
      if (this.mode2.getValue().equals(ElytraFlightMode.BOUNCE)
         && (Boolean)this.delay2.getValue()
         && Globals.mc.player.isFallFlying()
         && !this.obstaclePasserRunning
         && this.rubberbandCooldown <= 0) {
         if (this.getDistanceToGround(true) <= 0.3) {
            this.airPacketTicks = 0;
         }

         if (!Globals.mc.player.onGround() && send.getPacket() instanceof ServerboundMovePlayerPacket) {
            this.airPacketTicks++;
         }

         boolean flag = this.airPacketTicks <= 4;

         this.queueingPackets = flag;
         if (this.queueingPackets) {
            this.packetQueue.add(send.getPacket());
            send.setCancelled(true);
            this.debug("queued " + send.getPacket().getClass().getSimpleName());
            elytraFly = this;
         } else {
            Packet packet4;
            for (ElytraFly elytraFly2 = this; (packet4 = elytraFly2.packetQueue.poll()) != null; elytraFly2 = this) {
               PingSpoof.sendPacketImmediate(packet4);
               this.debug("sent queued packet " + packet4.getClass().getSimpleName());
            }

            this.debug("real " + send.getPacket().getClass().getSimpleName());
            elytraFly = this;
         }
      } else {
         elytraFly = this;
         this.queueingPackets = false;
      }

      if (!elytraFly.queueingPackets && !this.packetQueue.isEmpty()) {
         this.flushPacketQueue();
      }
   }

   @Subscribe
   private void onRenderEntityState(EventRenderEntity$State state) {
      EntityRenderState entityRenderState;
      if (this.mode2.getValue().equals(ElytraFlightMode.BOOST)
         && (Boolean)this.automatic.getValue()
         && Globals.mc.player.isFallFlying()
         && (entityRenderState = state.getRenderState()) instanceof LivingEntityRenderState) {
         ((LivingEntityRenderState)entityRenderState).xRot = this.elytraFlyHelper.getCurrentPitch();
      }

      EntityRenderState entityRenderState2;
      if (this.mode2.getValue().equals(ElytraFlightMode.PITCH_PILOT)
         && Globals.mc.player.isFallFlying()
         && (entityRenderState2 = state.getRenderState()) instanceof LivingEntityRenderState) {
         ((LivingEntityRenderState)entityRenderState2).xRot = this.pitchPilotPitch;
      }
   }

   private float computeControlPitch(PlayerInput playerInput, float f) {
      if (playerInput.jumping()) {
         return playerInput.hasHorizontalInput() ? -35.0F : -90.0F;
      } else if (playerInput.sneaking()) {
         return playerInput.hasHorizontalInput() ? 35.0F : 90.0F;
      } else if (playerInput.hasHorizontalInput() && this.flyTicks >= 0) {
         return -1.0547F;
      } else if ((Boolean)this.control2.getValue()) {
         return this.strict.getValue() && Globals.mc.player.tickCount % 2 <= 0 ? 90.0F : -90.0F;
      } else {
         return f;
      }
   }

   @Override
   public void onDisable() {
      if (this.fireworkRocketEntity != null && Globals.mc.level != null) {
         this.fireworkRocketEntity.discard();
      }

      this.fireworkRocketEntity = null;
      this.bounceActive = false;
      this.leftGround = false;
      this.flushPacketQueue();
      if (Globals.mc.player != null
         && (this.mode2.getValue().equals(ElytraFlightMode.BOUNCE) || this.mode2.getValue().equals(ElytraFlightMode.PACKET) && (Boolean)this.onGround.getValue())) {
         Globals.mc.player.setSprinting(false);
      }

      if ((Boolean)this.highwayObstaclePasser.getValue()) {
         ElytraFlyPathHelper.cancelObstaclePass();
      }
   }

   public double applyAcceleration(PlayerInput playerInput, double d) {
      double d2 = d;
      if ((Boolean)this.mode2.getValue().acceleration.getValue()) {
         if (this.currentSpeed > d) {
            d = this.currentSpeed;
         }

         if (playerInput.hasHorizontalInput() && !Globals.mc.player.onGround()) {
            double d3;
            if ((d3 = d + this.mode2.getValue().accelerationSpeed.getValue() / 20.0) > this.mode2.getValue().accelerationMaxSpeed.getValue()) {
               d3 = this.mode2.getValue().accelerationMaxSpeed.getValue();
            }

            this.currentSpeed = d3;
            return d3;
         } else {
            this.currentSpeed = d2;
            return d2;
         }
      } else {
         this.currentSpeed = d2;
         return d;
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onPacketReceive(EventPacket$Receive receive) {
      if (receive.getPacket() instanceof ClientboundPlayerPositionPacket) {
         this.longQueue.add(System.currentTimeMillis());
         this.debug("rubberband " + this.longQueue.size());
         if (this.mode2.getValue().equals(ElytraFlightMode.PACKET) && (Boolean)this.autoRestart.getValue() && this.longQueue.size() >= 5) {
            this.restartCooldown = 30;
            this.longQueue.clear();
         }

         this.timer4.reset();
         this.currentSpeed = 0.0;
         if (Globals.mc.player.isFallFlying()) {
            this.elytraFlyHelper.reset(true);
         }
      }
   }
}
