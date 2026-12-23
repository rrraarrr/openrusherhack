package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.impl.baritone.BaritonePathHelper;
import org.rusherhack.client.impl.util.enums.MovementMode;
import org.rusherhack.client.impl.util.switchmap.StepSwitchMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinLocalPlayer;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventTimerSpeed;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventMove$FallOnBlock;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.impl.events.game.EventEntityStep;
import org.rusherhack.client.impl.events.game.EventPlayerDeath;
import org.rusherhack.client.impl.events.game.EventEntityStepHeight;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class Step extends ToggleableModule {
   private final BooleanSetting reverse = new BooleanSetting("Reverse", false);
   private final NumberSetting<Float> height = new NumberSetting<>("Height", 2.0F, 0.5F, 10.0F).incremental(0.5);
   private boolean reverseStepping;
   private boolean strictReverseActive;
   private final ConcurrentLinkedQueue<Packet<?>> packetQueue;
   private final BooleanSetting strict = new BooleanSetting("Strict", false);
   private final BooleanSetting riding = new BooleanSetting("Riding", true);
   private final double[] doubles;
   private final NumberSetting<Integer> packetRate = new NumberSetting<>("PacketRate", 4, 2, 10).setVisibility(() -> this.mode.getValue() == StepMode.NCP);
   private final BooleanSetting upwards = new BooleanSetting("Upwards", true);
   private int timerTicks;
   private final double[] doubles2;
   private final NumberSetting<Float> height2 = new NumberSetting<>("Height", 2.0F, 1.0F, 2.5F).incremental(0.5);
   private final double[] doubles3;
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 10.0F, 0.1F, 10.0F).incremental(0.1).setVisibility(() -> !(Boolean)this.strict.getValue());
   private double baseStepHeight;
   private final double[] doubles4;
   private final EnumSetting<StepMode> mode = new EnumSetting<>("Mode", StepMode.NCP);
   private final BooleanSetting timer = new BooleanSetting("Timer", false).setVisibility(() -> this.mode.getValue() == StepMode.NCP);
   private float timerSpeed;

   public Step() {
      super("Step", "Quickly step on blocks", ModuleCategory.MOVEMENT);
      double[] doubles5 = new double[]{0.42, 0.0, 0.0};
      doubles5[1] = 0.75;
      doubles5[2] = 1.0;
      this.doubles4 = doubles5;
      double[] doubles6 = new double[]{0.42, 0.0, 0.0, 0.0, 0.0, 0.0};
      doubles6[1] = 0.75;
      doubles6[2] = 1.0;
      doubles6[3] = 1.16;
      doubles6[4] = 1.23;
      doubles6[5] = 1.2;
      this.doubles = doubles6;
      double[] doubles7 = new double[]{0.42, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0};
      doubles7[1] = 0.78;
      doubles7[2] = 0.63;
      doubles7[3] = 0.51;
      doubles7[4] = 0.9;
      doubles7[5] = 1.21;
      doubles7[6] = 1.45;
      doubles7[7] = 1.43;
      this.doubles3 = doubles7;
      double[] doubles8 = new double[]{0.42, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0};
      doubles8[1] = 0.821;
      doubles8[2] = 0.699;
      doubles8[3] = 0.599;
      doubles8[4] = 1.022;
      doubles8[5] = 1.372;
      doubles8[6] = 1.652;
      doubles8[7] = 1.869;
      doubles8[8] = 2.019;
      doubles8[9] = 1.907;
      this.doubles2 = doubles8;
      this.packetQueue = new ConcurrentLinkedQueue<>();
      this.timerSpeed = 1.0F;
      this.upwards.addSubSettings(this.height2, this.riding, this.mode, this.timer, this.packetRate);
      this.reverse.addSubSettings(this.strict, this.height, this.speed);
      this.registerSettings(this.upwards, this.reverse);
   }

   private void sendStepOffsets(double[] doubles5, double d) {

      for (int i = 0; i < doubles5.length; i++) {
         double d2 = doubles5[i] * Math.min(d, 1.0);
         Pos pos = new Pos(
            Globals.mc.player.getX(),
            Globals.mc.player.getY() + d2,
            Globals.mc.player.getZ(),
            Globals.mc.player.onGround(),
            Globals.mc.player.horizontalCollision
         );
         if (i > this.packetRate.getValue()) {
            this.packetQueue.add(pos);
         } else {
            Globals.mc.player.connection.send(pos);
         }
      }

      if ((Boolean)this.timer.getValue()) {
         this.timerSpeed = 1.0F / doubles5.length;
         this.timerTicks = 1;
      }
   }

   @Override
   public void onDisable() {
      this.timerSpeed = 1.0F;
      BaritonePathHelper.baritoneController.setAssumeStep(false);
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   @Subscribe
   private void onTimerSpeed(EventTimerSpeed event) {
      if (this.timerSpeed != 1.0F) {
         event.setSpeed(this.timerSpeed);
         event.setOverrideTimer(true);
      }
   }

   @Subscribe
   private void onPlayerDeath(EventPlayerDeath event) {
      this.packetQueue.clear();
   }

   @Subscribe
   private void onEntityStepHeight(EventEntityStepHeight event) {
      LivingEntity living;
      if ((living = event.getEntity()) != null && Globals.mc.player != null) {
         if (living.equals(Globals.mc.player)
            || (Boolean)this.riding.getValue() && (Globals.mc.player.getControlledVehicle() == null || living.equals(Globals.mc.player.getControlledVehicle()))) {
            event.setStepHeight(this.height2.getValue());
         }
      }
   }

   @Override
   public void onEnable() {
      this.packetQueue.clear();
   }

   @Subscribe
   private void onMoveFallOnBlock(EventMove$FallOnBlock fallOnBlock) {
      if (this.reverseStepping && !(fallOnBlock.getY() >= 0.0)) {
         this.reverseStepping = false;
         if (fallOnBlock.getBlock() instanceof SlimeBlock || fallOnBlock.getBlock() instanceof BedBlock) {
            fallOnBlock.setY(0.0);
         }
      }
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundMovePlayerPacket) {
         ServerboundMovePlayerPacket packet2 = (ServerboundMovePlayerPacket)packet;
         if (!this.packetQueue.isEmpty() && !this.packetQueue.contains(packet2)) {
            send.setCancelled(true);
         }
      }
   }

   @Subscribe(stage = Stage.ALL)
   private void onEntityStep(EventEntityStep event) {
      LivingEntity living;
      if ((living = event.getEntity()) != null && Globals.mc.player != null) {
         if (living.equals(Globals.mc.player)
            || (Boolean)this.riding.getValue() && (Globals.mc.player.getControlledVehicle() == null || living.equals(Globals.mc.player.getControlledVehicle()))) {
            switch (StepSwitchMap.ints[event.getStage().ordinal()]) {
               case 1:
                  this.baseStepHeight = living.getAttributeValue(Attributes.STEP_HEIGHT);
                  if (!(Boolean)this.upwards.getValue() || !this.packetQueue.isEmpty() || !living.onGround()) {
                     return;
                  }
                  break;
               case 2:
                  double d = event.getStepHeight();
                  if (this.mode.getValue() == StepMode.NCP && living.equals(Globals.mc.player) && d > this.baseStepHeight) {
                     if (d <= 1.0) {
                        this.sendStepOffsets(this.doubles4, d);
                        return;
                     }

                     if (d <= 1.5) {
                        this.sendStepOffsets(this.doubles, d);
                        return;
                     }

                     if (d <= 2.0) {
                        this.sendStepOffsets(this.doubles3, d);
                        return;
                     }

                     this.sendStepOffsets(this.doubles2, d);
                     return;
                  }
               case 3:
            }
         }
      }
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      this.packetQueue.clear();
   }

   @Subscribe(stage = Stage.ALL)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (!this.strictReverseActive) {
         if (event.getStage() == Stage.POST) {
            if (this.timerTicks > 0) {
               this.timerTicks--;
            } else {
               if ((Boolean)this.timer.getValue()) {
                  this.timerSpeed = 1.0F;
               }
            }
         } else {
            BaritonePathHelper.baritoneController.setAssumeStep(true);
            int n;
            if (!this.packetQueue.isEmpty() && this.timerTicks <= 0) {
               for (n = 0; n < this.packetRate.getValue(); n++) {
                  Packet packet;
                  if ((packet = this.packetQueue.peek()) != null) {
                     Globals.mc.player.connection.send(packet);
                     this.packetQueue.poll();
                  }
               }
            }

            if ((Boolean)this.reverse.getValue() && ((IMixinLocalPlayer)Globals.mc.player).wasLastOnGround() && !Globals.mc.player.onGround()) {
               Vec3 vec;
               if (!((vec = Globals.mc.player.getDeltaMovement()).y > 0.0)
                  && !PlayerUtils.getInput().jumping()
                  && !Globals.mc.player.isInWater()
                  && !Globals.mc.player.isInLava()
                  && !Globals.mc.player.onClimbable()) {
                  if (!Speed.INSTANCE.isToggled() || Speed.INSTANCE.mode.getValue() != MovementMode.STRAFE && Speed.INSTANCE.mode.getValue() != MovementMode.ON_GROUND) {
                     double d = 0.0;
                     double d2;
                     double d3 = d2 = 0.0;

                     while (true) {
                        if (!(d3 <= this.height.getValue().floatValue() + 0.1)) {
                           d3 = d;
                           break;
                        }

                        if (!Globals.mc.level.noCollision(Globals.mc.player.getBoundingBox().move(0.0, -d2, 0.0))) {
                           d3 = d2;
                           break;
                        }

                        d3 = d2 += 0.1;
                     }

                     if (!(d3 < 0.5)) {
                        if (!(Boolean)this.strict.getValue()) {
                           this.reverseStepping = true;
                           Globals.mc.player.setDeltaMovement(vec.x, -this.speed.getValue(), vec.z);
                        } else {
                           this.strictReverseActive = true;
                           ((IMixinLocalPlayer)Globals.mc.player).invokeSendPosition();
                           event.setCancelled(true);
                           double d4 = vec.x;
                           double d5 = vec.z;

                           for (int i = 0; i < 2; ) {
                              Globals.mc.player.setDeltaMovement(0.0, vec.y, 0.0);
                              i++;
                              Globals.mc.player.tick();
                           }

                           Globals.mc.player.setDeltaMovement(d4, vec.y, d5);
                           this.strictReverseActive = false;
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
