package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.impl.util.switchmap.VelocitySwitchMap;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.ItemEnchantHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.packet.IMixinClientboundExplodePacket;
import org.rusherhack.client.api.accessors.packet.IMixinClientboundSetEntityMotionPacket;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.impl.events.game.EventPlayerPush;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class Velocity extends ToggleableModule {
   private int transactionDelayTicks;
   private ServerboundMovePlayerPacket serverboundMovePlayerPacket;
   private boolean jumpSprintActive;
   private final Timer timer = new Timer();
   private final Set<ServerboundPongPacket> serverboundPongPacketSet;
   private boolean receivedKnockback;
   private final NumberSetting<Integer> numberSetting;
   private final NumberSetting<Integer> numberSetting2;
   private final BooleanSetting booleanSetting;
   private final BooleanSetting water = new BooleanSetting("Water", true).setVisibility(() -> this.mode.getValue() != VelocityP.GRIM);
   private final BooleanSetting blocks = new BooleanSetting("Blocks", true);
   private final NumberSetting<Integer> vertical = new NumberSetting<>("Vertical", 0, 0, 100).setVisibility(() -> this.mode.getValue() != VelocityP.JUMP);
   private int pendingGrimTicks;
   private final BooleanSetting pushing = new BooleanSetting("Pushing", true);
   private final BooleanSetting entities = new BooleanSetting("Entities", true);
   private final BooleanSetting booleanSetting2;
   private final NumberSetting<Integer> horizontal = new NumberSetting<>("Horizontal", 0, 0, 100).setVisibility(() -> this.mode.getValue() != VelocityP.JUMP);
   private final Queue<ClientboundPingPacket> clientboundPingPacketQueue;
   private EnumSetting<VelocityP> mode = new EnumSetting<>("Mode", VelocityP.NEW_GRIM);
   private boolean justTeleported;

   @Override
   public String getMetadata() {
      if (this.mode.getValue() != VelocityP.VANILLA) {
         return this.mode.getDisplayValue();
      }

      Object[] args = new Object[]{this.horizontal.getValue(), null};
      args[1] = this.vertical.getValue();
      return String.format("H: %s, V: %s", args);
   }

   @Subscribe
   private void onPlayerPush(EventPlayerPush event) {
      if ((Boolean)this.pushing.getValue()) {
         switch (VelocitySwitchMap.ints[event.getPushType().ordinal()]) {
            case 1:
               if ((Boolean)this.entities.getValue()) {
                  if (Globals.mc.player.isUsingItem() && ItemEnchantHelper.hasRiptide(Globals.mc.player.getUseItem()) && Globals.mc.player.isInWaterOrRain()) {
                     return;
                  }

                  event.setCancelled(true);
                  return;
               }
               break;
            case 2:
               if ((Boolean)this.blocks.getValue()) {
                  event.setCancelled(true);
                  return;
               }
               break;
            case 3:
               if ((Boolean)this.water.getValue() && this.mode.getValue() != VelocityP.GRIM) {
                  event.setCancelled(true);
               }
         }
      }
   }

   @Subscribe(stage = Stage.PRE, priority = -1000)
   private void onPacketSend(EventPacket$Send send) {
      switch (this.mode.getValue().ordinal()) {
         case 1:
            Packet packet;
            if ((packet = send.getPacket()) instanceof ServerboundMovePlayerPacket) {
               ServerboundMovePlayerPacket packet2 = (ServerboundMovePlayerPacket)packet;
               if (!send.isCancelled()) {
                  this.serverboundMovePlayerPacket = packet2;
                  return;
               }
            }

            return;
         case 2:
            Packet packet3;
            if ((packet3 = send.getPacket()) instanceof ServerboundPongPacket) {
               ServerboundPongPacket packet4 = (ServerboundPongPacket)packet3;
               if (this.transactionDelayTicks == 0) {
                  if (this.serverboundPongPacketSet.contains(packet4)) {
                     this.serverboundPongPacketSet.remove(packet4);
                     return;
                  }

                  ClientboundPingPacket packet5;
                  if ((packet5 = this.clientboundPingPacketQueue.poll()) != null) {
                     ServerboundPongPacket packet6 = new ServerboundPongPacket(packet5.getId());
                     this.serverboundPongPacketSet.add(packet6);
                     Globals.mc.player.connection.send(packet6);
                  }
               }
            }

            if (send.getPacket() instanceof ServerboundInteractPacket && send.getStage() == Stage.PRE) {
               Velocity velocity = this;

               ClientboundPingPacket packet7;
               while ((packet7 = velocity.clientboundPingPacketQueue.poll()) != null) {
                  ServerboundPongPacket packet8 = new ServerboundPongPacket(packet7.getId());
                  velocity = this;
                  this.serverboundPongPacketSet.add(packet8);
                  Globals.mc.player.connection.send(packet8);
               }
            }
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      if (this.mode.getValue() != VelocityP.JUMP && !Globals.mc.player.isFallFlying()) {
         this.handlePacket(receive.getPacket(), receive);
      }
   }

   public Velocity() {
      super("Velocity", "Reduces knockback velocity", ModuleCategory.MOVEMENT);
      NumberSetting setting = new NumberSetting<>("TransactionDelay", 50, 10, 200).setVisibility(() -> {
         if (this.mode.getValue() == VelocityP.NEW_GRIM) {
            return true;
         } else {
            return false;
         }
      });
      this.numberSetting2 = setting.setHidden(true);
      Integer n = 10;
      setting = new NumberSetting<>("PauseTicks", n, 1, 200).setVisibility(() -> {
         if (this.mode.getValue() == VelocityP.NEW_GRIM) {
            return true;
         } else {
            return false;
         }
      });
      this.numberSetting = setting.setHidden(true);
      BooleanSetting setting2 = new BooleanSetting("Debug", false);
      this.booleanSetting = setting2.setHidden(true);
      BooleanSetting setting3 = new BooleanSetting("GrimMotionTest", true);
      this.booleanSetting2 = setting3.setHidden(true);
      this.clientboundPingPacketQueue = new ArrayDeque<>();
      this.serverboundPongPacketSet = new HashSet<>();
      String[] strings = new String[]{"AntiKnockback", null, null};
      strings[1] = "AntiKB";
      strings[2] = "NoPush";
      this.addAliases(strings);
      this.pushing.addSubSettings(this.entities, this.water, this.blocks);
      this.registerSettings(this.pushing, this.mode, this.horizontal, this.vertical, this.numberSetting2, this.numberSetting, this.booleanSetting, this.booleanSetting2);
   }

   @Subscribe(priority = -1000, stage = Stage.ALL)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (event.getStage().equals(Stage.PRE) && this.pendingGrimTicks > 0) {
         if ((Boolean)this.booleanSetting.getValue()) {
            ChatUtils.print(System.currentTimeMillis() + " sent 2");
         }

         this.pendingGrimTicks--;
      }
   }

   private void handlePacket(Packet<?> packet, EventPacket$Receive receive) {
      if (this.mode.getValue() == VelocityP.NEW_GRIM) {
         if (packet instanceof ClientboundPlayerPositionPacket) {
            this.receivedKnockback = false;
            this.justTeleported = true;
            this.timer.reset();
            return;
         }

         if (!this.timer.ticksPassed(this.numberSetting.getValue())) {
            this.justTeleported = false;
            return;
         }

         if (packet instanceof ClientboundPingPacket packet2) {
            if (this.receivedKnockback) {
               this.transactionDelayTicks = this.numberSetting2.getValue();
            }

            if (this.transactionDelayTicks > 0) {
               this.clientboundPingPacketQueue.add(packet2);
               receive.setCancelled(true);
            }

            return;
         }
      }

      if (packet instanceof ClientboundBundlePacket) {
         ClientboundBundlePacket packet3;
         (packet3 = (ClientboundBundlePacket)packet).subPackets().forEach(a -> this.handlePacket((Packet<?>)a, receive));
      } else if (!(packet instanceof ClientboundSetEntityMotionPacket packet4)) {
         if (packet instanceof ClientboundExplodePacket packet5) {
            if (!this.justTeleported || this.mode.getValue() != VelocityP.NEW_GRIM) {
               Optional opt = packet5.playerKnockback();
               if ((Boolean)this.booleanSetting.getValue()) {
                  ChatUtils.print(System.currentTimeMillis() + " receive explosion packet " + opt);
               }

               if (!opt.isEmpty()) {
                  double d = ((Vec3)opt.get()).x;
                  double d2 = ((Vec3)opt.get()).y;
                  double d3 = ((Vec3)opt.get()).z;
                  if (d != 0.0 || d2 != 0.0 || d3 != 0.0) {
                     ClientboundExplodePacket packet6;
                     switch (this.mode.getValue().ordinal()) {
                        case 1:
                           this.pendingGrimTicks = 1;
                           packet6 = packet5;
                           break;
                        case 2:
                           this.receivedKnockback = true;
                        default:
                           packet6 = packet5;
                     }

                     IMixinClientboundExplodePacket clientboundExplodePacket = (IMixinClientboundExplodePacket)(Object)packet6;
                     clientboundExplodePacket.setPlayerKnockback(
                        Optional.of(
                           new Vec3(
                              d * (this.horizontal.getValue().intValue() / 100.0F),
                              d2 * (this.vertical.getValue().intValue() / 100.0F),
                              d3 * (this.horizontal.getValue().intValue() / 100.0F)
                           )
                        )
                     );
                  }
               }
            }
         } else {
            this.justTeleported = false;
         }
      } else if ((!this.justTeleported || this.mode.getValue() != VelocityP.NEW_GRIM) && packet4.getId() == Globals.mc.player.getId()) {
         IMixinClientboundSetEntityMotionPacket clientboundSetEntityMotionPacket;
         Vec3 vec = (clientboundSetEntityMotionPacket = (IMixinClientboundSetEntityMotionPacket)packet4).getMotion();
         double d4 = vec.x;
         double d5 = vec.y;
         double d6 = vec.z;
         if ((Boolean)this.booleanSetting.getValue()) {
            long l = System.currentTimeMillis();
            double d7 = d4 / 8000.0;
            double d8 = d5 / 8000.0;
            double d9 = d6 / 8000.0;
            ChatUtils.print(l + " receive velocity packet " + d7 + " " + d8 + " " + d9);
         }

         if (d4 != 0.0 || d5 != 0.0 || d6 != 0.0) {
            double d10 = Math.abs(d4 / 8000.0);
            double d11 = Math.abs(d6 / 8000.0);
            boolean flag = !(!(d10 > 0.01) && !(d11 > 0.01) && (!(Boolean)this.booleanSetting2.getValue() || !(d5 / 8000.0 > 0.03)));

            Velocity velocity;
            switch (this.mode.getValue().ordinal()) {
               case 1:
                  if (!flag) {
                     return;
                  }

                  velocity = this;
                  this.pendingGrimTicks = 1;
                  break;
               case 2:
                  if (!flag) {
                     this.receivedKnockback = false;
                     return;
                  }

                  this.receivedKnockback = true;
                  this.justTeleported = false;
               default:
                  velocity = this;
            }

            if (velocity.horizontal.getValue().equals(0) && this.vertical.getValue().equals(0)) {
               receive.setCancelled(true);
            } else {
               clientboundSetEntityMotionPacket.setMotion(
                  vec.multiply(this.horizontal.getValue().intValue() / 100.0, this.vertical.getValue().intValue() / 100.0, this.horizontal.getValue().intValue() / 100.0)
               );
            }
         }
      }
   }

   @Subscribe(priority = 1000)
   private void onUpdate(EventUpdate event) {
      switch ((VelocityP)this.mode.getValue()) {
         case NEW_GRIM:
            if (this.pendingGrimTicks > 0) {
               if ((Boolean)this.booleanSetting.getValue()) {
                  ChatUtils.print(System.currentTimeMillis() + " sent 1");
               }

               if (this.serverboundMovePlayerPacket != null) {
                  PosRot posRot = new PosRot(
                     this.serverboundMovePlayerPacket.getX(Globals.mc.player.getX()),
                     this.serverboundMovePlayerPacket.getY(Globals.mc.player.getY()),
                     this.serverboundMovePlayerPacket.getZ(Globals.mc.player.getZ()),
                     this.serverboundMovePlayerPacket.getYRot(RusherHackClient.rusherHackClient.getRotationManager().lastSentYaw),
                     this.serverboundMovePlayerPacket.getXRot(RusherHackClient.rusherHackClient.getRotationManager().lastSentPitch),
                     this.serverboundMovePlayerPacket.isOnGround(),
                     this.serverboundMovePlayerPacket.horizontalCollision()
                  );
                  this.serverboundMovePlayerPacket = posRot;
                  Globals.mc.player.connection.send(posRot);
               }

               Globals.mc
                  .player
                  .connection
                  .send(new ServerboundPlayerActionPacket(Action.STOP_DESTROY_BLOCK, Globals.mc.player.blockPosition().above(), Direction.DOWN));
               return;
            }
            break;
         case VANILLA:
            if (this.transactionDelayTicks > 0) {
               this.transactionDelayTicks--;
            }

            this.receivedKnockback = false;
            return;
         case GRIM:
            if (Globals.mc.player.hurtTime > 0 && Globals.mc.player.hurtTime < 10) {
               if (!Globals.mc.player.isSprinting()) {
                  Globals.mc.player.setSprinting(this.jumpSprintActive = true);
                  return;
               }

               if (Globals.mc.player.onGround()) {
                  Globals.mc.player.jumpFromGround();
                  return;
               }
            } else if (this.jumpSprintActive) {
               Globals.mc.player.setSprinting(this.jumpSprintActive = false);
            }
      }
   }

   @Override
   public void onEnable() {
      this.pendingGrimTicks = this.transactionDelayTicks = 0;
      this.jumpSprintActive = this.receivedKnockback = this.justTeleported = false;
   }
}
