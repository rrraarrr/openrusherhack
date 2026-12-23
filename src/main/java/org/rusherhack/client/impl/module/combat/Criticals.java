package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.util.switchmap.CriticalsSwitchMap;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventInteract;
import org.rusherhack.client.api.events.player.EventInteract$Action;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class Criticals extends ToggleableModule {
   private LivingEntity livingEntity;
   private final BooleanSetting strict = new BooleanSetting("Strict", true).setVisibility(() -> this.mode.getValue() == CriticalsMode.PACKET);
   public static Criticals INSTANCE;
   private final double[] doubles;
   private final double[] doubles2;
   private final Timer timer = new Timer();
   private boolean stoppedSprinting;
   private final EnumSetting<CriticalsMode> mode = new EnumSetting<>("Mode", "Method to achieve critical hits", CriticalsMode.DELAY);
   private final BooleanSetting whileSprinting = new BooleanSetting("WhileSprinting", "Allows criticals while sprinting", true);

   @Subscribe
   private void onMove(EventMove event) {
      if (this.mode.getValue() == CriticalsMode.DELAY && this.livingEntity != null) {
         if (this.stoppedSprinting) {
            Globals.mc.player.setSprinting(false);
         }
      }
   }

   @Subscribe(stage = Stage.ALL)
   private void onInteract(EventInteract event) {
      if (event.getAction() == EventInteract$Action.ATTACK) {
         switch (CriticalsSwitchMap.ints[event.getStage().ordinal()]) {
            case 1:
               Entity entity;
               if (!((entity = event.getTargetEntity()) instanceof LivingEntity)) {
                  return;
               } else {
                  LivingEntity living = (LivingEntity)entity;
                  if (!Globals.mc.player.isInWater()
                     && !Globals.mc.player.onClimbable()
                     && !Globals.mc.player.hasEffect(MobEffects.BLINDNESS)
                     && !Globals.mc.player.isPassenger()) {
                     if (RusherHackAPI.getServerState().isPlayerSprinting()) {
                        if (!(Boolean)this.whileSprinting.getValue()) {
                           return;
                        }

                        this.stoppedSprinting = true;
                        if (this.mode.getValue() != CriticalsMode.DELAY) {
                           Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.STOP_SPRINTING));
                        } else {
                           Globals.mc.player.setSprinting(false);
                        }
                     }

                     if ((Globals.mc.player.verticalCollisionBelow || this.mode.getValue() != CriticalsMode.PACKET && this.mode.getValue() != CriticalsMode.JUMP)
                        && !PlayerUtils.isStuck()) {
                        switch ((CriticalsMode)this.mode.getValue()) {
                           case PACKET:
                              double[] doubles3 = this.strict.getValue() ? this.doubles : this.doubles2;
                              int n = doubles3.length;

                              int n2;
                              for (n2 = 0; n2 < n; ) {
                                 double d = doubles3[n2];
                                 ClientPacketListener clientPacketListener = Globals.mc.player.connection;
                                 double x = Globals.mc.player.getX();
                                 double d2 = Globals.mc.player.getY() + d;
                                 double z = Globals.mc.player.getZ();
                                 n2++;
                                 clientPacketListener.send(new Pos(x, d2, z, false, Globals.mc.player.horizontalCollision));
                              }
                              break;
                           case JUMP:
                              Globals.mc.player.jumpFromGround();
                              break;
                           case MOTION:
                              if (Globals.mc.player.onGround()) {
                                 Globals.mc.player.jumpFromGround();
                              }

                              Globals.mc.player.getDeltaMovement().subtract(0.0, 0.1, 0.0);
                              break;
                           case DELAY:
                              if (!Globals.mc.player.onGround() && !RusherHackAPI.getServerState().isPlayerSprinting() && PlayerUtils.getFallDistance() > 0.0F) {
                                 return;
                              }

                              if (Globals.mc.player.onGround()) {
                                 Globals.mc.player.jumpFromGround();
                              }

                              this.timer.reset();
                              this.livingEntity = living;
                              event.setCancelled(true);
                              return;
                        }

                        Globals.mc.player.crit(event.getTargetEntity());
                        return;
                     }

                     return;
                  }

                  return;
               }
            case 2:
               if (this.stoppedSprinting) {
                  this.stoppedSprinting = false;
                  if (this.mode.getValue() == CriticalsMode.DELAY) {
                     Globals.mc.player.setSprinting(true);
                     return;
                  } else if (!RusherHackAPI.getServerState().isPlayerSprinting()) {
                     Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_SPRINTING));
                  }
               }
         }
      }
   }

   public boolean isDelayingAttack() {
      if (!this.isToggled() || !this.mode.getValue().equals(CriticalsMode.DELAY) || this.livingEntity == null && this.timer.passed(50.0)) {
         return false;
      }

      return true;
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   @Subscribe(priority = 1000)
   private void onUpdate(EventUpdate event) {
      if (this.mode.getValue() == CriticalsMode.DELAY && this.livingEntity != null && !this.livingEntity.isDeadOrDying()) {
         if (this.stoppedSprinting) {
            Globals.mc.player.setSprinting(false);
         }

         if (RaycastHelper.getDistanceToEntity(this.livingEntity) > 3.0F) {
            this.livingEntity = null;
         } else {
            RusherHackAPI.getRotationManager().updateRotation(this.livingEntity);
            if (RusherHackAPI.getRotationManager().isLookingAt(this.livingEntity)) {
               if (!RusherHackAPI.getServerState().isPlayerSprinting()) {
                  if (this.timer.passed(1000.0) || this.timer.passed(50.0) && Globals.mc.player.onGround() || PlayerUtils.getFallDistance() > 0.0F) {
                     this.timer.reset();
                     Globals.mc.gameMode.attack(Globals.mc.player, this.livingEntity);
                     Globals.mc.player.connection.send(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
                     this.livingEntity = null;
                  }
               }
            }
         }
      } else {
         this.livingEntity = null;
      }
   }

   public boolean shouldPauseSprint() {
      if (this.isToggled() && (Boolean)this.whileSprinting.getValue() && this.livingEntity != null) {
         return true;
      } else {
         return false;
      }
   }

   public Criticals() {
      super("Criticals", "Always do critical hits", ModuleCategory.COMBAT);
      double[] doubles3 = new double[]{0.05, 0.0, 0.0, 0.0};
      doubles3[1] = 0.0;
      doubles3[2] = 0.012;
      doubles3[3] = 0.0;
      this.doubles2 = doubles3;
      double[] doubles4 = new double[]{0.062, 0.0, 0.0, 0.0};
      doubles4[1] = 0.0;
      doubles4[2] = 0.072;
      doubles4[3] = 0.0;
      this.doubles = doubles4;
      INSTANCE = this;
      this.registerSettings(this.mode, this.strict, this.whileSprinting);
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      if (send.getPacket() instanceof ServerboundSwingPacket && !this.timer.passed(25.0)) {
         send.setCancelled(true);
      }
   }
}
