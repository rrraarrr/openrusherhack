package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.impl.util.enums.ElytraFlightMode;
import org.rusherhack.client.impl.module.misc.PingSpoof;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Queue;
import java.util.function.Predicate;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.StatusOnly;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.client.IMixinMultiPlayerGameMode;
import org.rusherhack.client.api.accessors.entity.IMixinFireworkRocketEntity;
import org.rusherhack.client.api.accessors.world.IMixinClientLevel;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.events.game.EventStopFireworkBoost;
import org.rusherhack.client.impl.events.game.EventPlayerIsUsingItem;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class ElytraTweaks extends ToggleableModule {
   public final NumberSetting<Double> speed = new NumberSetting<>("Speed", 0.1, 0.01, 1.0).incremental(0.1);
   private final BooleanSetting booleanSetting;
   public static ElytraTweaks INSTANCE;
   private final BooleanSetting grimDisabler = new BooleanSetting("GrimDisabler", "Bypass grim movement checks when an elytra and fireworks are in your inventory", false);
   public final BooleanSetting fakeFlying = new BooleanSetting("FakeFlying", false);
   public final NumberSetting<Double> maxSpeed = new NumberSetting<>("MaxSpeed", 5.5, 1.0, 10.0).incremental(0.1);
   public boolean fakeFlyingActive;
   private final BooleanSetting rocketAcceleration = new BooleanSetting("RocketAcceleration", false);
   private int swappedChestSlot;
   private final Timer timer = new Timer();
   private double rocketSpeedMultiplier;
   private boolean pendingCleanup;
   private boolean refreshLoadedChunks;
   private Vec3 vec3;
   private int attachedRocketId;
   public long lastFakeFlyTime;
   private final BooleanSetting burst = new BooleanSetting("Burst", false);
   private boolean inUpdateTick;
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 5, 0, 20);
   private final BooleanSetting grimRocket = new BooleanSetting("GrimRocket", "Extend the lifespan of firework rockets on 2b2t", true);
   private final BooleanSetting inventory = new BooleanSetting("Inventory", true);
   private boolean extendingRocket;
   private final Queue<Packet<?>> packetQueue;
   private final Timer timer2 = new Timer();
   private final HashSet<ChunkPos> chunkPosSet;
   private final NumberSetting<Integer> burst2 = new NumberSetting<>("Burst", 20, 0, 20);
   private boolean shouldReleaseRocket;
   private final BooleanSetting noBounce = new BooleanSetting("NoBounce", false);
   private int burstCooldown;
   private InteractionHand interactionHand;
   private int burstTicks;
   private final BooleanSetting fixRocketDesync = new BooleanSetting("FixRocketDesync", false);

   @Override
   public void onDisable() {
      this.attachedRocketId = -1;
      this.removeAttachedFireworks();
      this.packetQueue.clear();
   }

   public static boolean hasAttachedFirework() {
      boolean flag = false;
      Iterator it = WorldUtils.getEntities().iterator();

      while (it.hasNext()) {
         Entity entity;
         IMixinFireworkRocketEntity fireworkRocketEntity;
         if ((entity = (Entity)it.next()) instanceof FireworkRocketEntity
            && (fireworkRocketEntity = (IMixinFireworkRocketEntity)entity).getAttachedEntity() != null
            && fireworkRocketEntity.getAttachedEntity().equals(Globals.mc.player)) {
            return true;
         }
      }

      return flag;
   }

   @Subscribe
   private void onStopFireworkBoost(EventStopFireworkBoost event) {
      if ((Boolean)this.grimDisabler.getValue() && !this.timer2.passed(1500.0)) {
         event.setCancelled(true);
      }
   }

   @Subscribe
   private void onRocketRemove(EventEntity$Remove remove) {
      Entity entity;
      IMixinFireworkRocketEntity fireworkRocketEntity;
      if ((Boolean)this.grimRocket.getValue()
         && (entity = remove.getEntity()) instanceof FireworkRocketEntity
         && (fireworkRocketEntity = (IMixinFireworkRocketEntity)entity).getAttachedEntity() != null
         && fireworkRocketEntity.getAttachedEntity().equals(Globals.mc.player)
         && this.attachedRocketId != -1) {
         this.extendingRocket = true;
         remove.setCancelled(true);
      }
   }

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if ((Boolean)this.fakeFlying.getValue()) {
         if (this.swappedChestSlot != -1) {
            if (this.swappedChestSlot >= 36 && this.swappedChestSlot <= 44) {
               InventoryUtils.swapSlots(6, this.swappedChestSlot - 36);
            }

            this.burstCooldown = this.delay.getValue();
            this.swappedChestSlot = -1;
         }
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.fakeFlying.getValue() && Globals.mc.player.getPose().equals(Pose.FALL_FLYING)) {
         Globals.mc.player.setPose(Pose.STANDING);
      }
   }

   private void useSlotItem(int n) {
      int n2;
      int n3;
      if (n < 36) {
         if (!(Boolean)this.inventory.getValue() || n == -1) {
            return;
         }

         int n4;
         if ((n4 = InventoryUtils.findItemHotbar(Items.AIR)) == -1) {
            n4 = 8;
         }

         InventoryUtils.swapSlots(n, n4);
         n3 = n2 = n4 + 36;
      } else {
         n3 = n2 = n;
      }

      InteractionHand hand = n3 < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
      if (hand == InteractionHand.MAIN_HAND) {
         InventoryUtils.setHotbarSlot(n2 - 36);
         ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
      }

      BlockStatePredictionHandler blockStatePredictionHandler = ((IMixinClientLevel)Globals.mc.level).invokeGetBlockStatePredictionHandler();
      int n5 = blockStatePredictionHandler.startPredicting().currentSequence();
      blockStatePredictionHandler.close();
      Globals.mc
         .player
         .connection
         .send(new ServerboundUseItemPacket(hand, n5, RusherHackAPI.getServerState().getPlayerYaw(), RusherHackAPI.getServerState().getPlayerPitch()));
      if (n < 36) {
         InventoryUtils.swapSlots(n, InventoryUtils.getSelectedHotbarSlot());
      }
   }

   @Subscribe
   private void onMove(EventMove event) {
      if ((Boolean)this.rocketAcceleration.getValue() && Globals.mc.player.isFallFlying() && hasAttachedFirework()) {
         Vec3 vec;
         event.setMotion((vec = event.getMotion()).x * this.rocketSpeedMultiplier, vec.y * this.rocketSpeedMultiplier, vec.z * this.rocketSpeedMultiplier);
         this.rocketSpeedMultiplier = Math.min(this.rocketSpeedMultiplier + this.speed.getValue() / 20.0, this.maxSpeed.getValue());
         this.vec3 = event.getMotion();
      } else {
         this.rocketSpeedMultiplier = 1.0;
         if (this.vec3 != null) {
            event.setMotion(this.vec3);
            Globals.mc.player.setDeltaMovement(this.vec3);
            this.vec3 = null;
         }
      }
   }

   @Subscribe(stage = Stage.ALL)
   private void onUpdate(EventUpdate event) {
      ElytraTweaks elytraTweaks;
      if (event.getStage().equals(Stage.PRE)) {
         this.swappedChestSlot = -1;
         this.inUpdateTick = true;
         if ((Boolean)this.burst.getValue()) {
            int n = this.burstTicks;
            this.burstTicks++;
            if (n < this.burst2.getValue()) {
               elytraTweaks = this;
               this.fakeFlyingActive = true;
            } else if (this.burstCooldown > 0) {
               elytraTweaks = this;
               this.burstCooldown--;
               this.fakeFlyingActive = false;
            } else {
               elytraTweaks = this;
               this.burstTicks = 0;
               this.fakeFlyingActive = true;
            }
         } else {
            elytraTweaks = this;
            this.fakeFlyingActive = true;
         }
      } else {
         if (event.getStage().equals(Stage.POST)) {
            this.inUpdateTick = false;
         }

         elytraTweaks = this;
      }

      if ((Boolean)elytraTweaks.fakeFlying.getValue() && event.getStage().equals(Stage.ON)) {
         if (!ElytraFly.INSTANCE.isToggled() || (!ElytraFly.INSTANCE.mode2.getValue().equals(ElytraFlightMode.PACKET) || ElytraFly.INSTANCE.restartCooldown <= 0) && !ElytraFly.INSTANCE.obstaclePasserRunning) {
            if (!Globals.mc.player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
               Predicate<ItemStack> predicate = ItemUtils::isGlideable;
               int n2 = InventoryUtils.findItem(predicate, true, false);
               if (this.fakeFlyingActive) {
                  this.lastFakeFlyTime = System.currentTimeMillis();
                  if (n2 >= 36 && n2 <= 44) {
                     InventoryUtils.swapSlots(6, n2 - 36);
                     this.swappedChestSlot = n2;
                     Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_FALL_FLYING));
                     if (this.interactionHand != null) {
                        Globals.mc
                           .player
                           .connection
                           .send(new ServerboundUseItemPacket(this.interactionHand, 0, ServerState.serverState.getPlayerYaw(), ServerState.serverState.getPlayerPitch()));
                        this.interactionHand = null;
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      if ((Boolean)this.grimRocket.getValue() && send.getPacket() instanceof ServerboundPongPacket) {
         this.refreshLoadedChunks = true;
      }

      Packet packet;
      if ((Boolean)this.fakeFlying.getValue() && this.interactionHand == null && (packet = send.getPacket()) instanceof ServerboundUseItemPacket) {
         ServerboundUseItemPacket packet2 = (ServerboundUseItemPacket)packet;
         if (Globals.mc.player.getItemInHand(packet2.getHand()).is(Items.FIREWORK_ROCKET)) {
            this.interactionHand = packet2.getHand();
         }
      }
   }

   @Subscribe(stage = Stage.POST, priority = -100)
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundSetEntityMotionPacket
         && ((ClientboundSetEntityMotionPacket)packet).getId() == Globals.mc.player.getId()
         && !receive.isCancelled()) {
         this.rocketSpeedMultiplier = 1.0;
      }
   }

   @Subscribe(stage = Stage.ALL)
   private void onPlayerIsUsingItem(EventPlayerIsUsingItem event) {
      if ((Boolean)this.fakeFlying.getValue()) {
         if (!ElytraFly.INSTANCE.isToggled() || (!ElytraFly.INSTANCE.mode2.getValue().equals(ElytraFlightMode.PACKET) || ElytraFly.INSTANCE.restartCooldown <= 0) && !ElytraFly.INSTANCE.obstaclePasserRunning) {
            boolean flag = this.inUpdateTick && event.getStage().equals(Stage.ON) && this.fakeFlyingActive;

            event.setUsingItem(flag);
         }
      }
   }

   @Subscribe
   private void onUpdate2(EventUpdate event) {
      if (this.pendingCleanup) {
         this.extendingRocket = false;
         this.attachedRocketId = -1;
         this.removeAttachedFireworks();
         this.shouldReleaseRocket = false;
         this.pendingCleanup = false;
      }

      if ((Boolean)this.grimDisabler.getValue()
         && this.timer2.passed(1000.0)
         && !hasAttachedFirework()
         && ((Boolean)this.booleanSetting.getValue() || !Globals.mc.player.onGround())
         && !Globals.mc.player.isInWater()
         && !Globals.mc.player.hasEffect(MobEffects.LEVITATION)) {
         int n;
         if ((n = InventoryUtils.findItem(Items.FIREWORK_ROCKET, true, true)) >= (this.inventory.getValue() ? 0 : 36)) {
            int n2 = InventoryUtils.getSelectedHotbarSlot();
            boolean flag;
            ItemStack stack;
            boolean flag2 = !(flag = (stack = Globals.mc.player.getItemBySlot(EquipmentSlot.CHEST)).is(Items.ELYTRA)) && !stack.isEmpty();

            int n3 = InventoryUtils.findItem(Items.ELYTRA, true, true);
            if (!flag) {
               if (n3 < (this.inventory.getValue() ? 0 : 36)) {
                  return;
               }

               this.useSlotItem(n3);
            }

            Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_FALL_FLYING));
            this.useSlotItem(n);
            this.timer2.reset();
            if (flag2) {
               this.useSlotItem(n3);
            }

            InventoryUtils.setHotbarSlot(n2);
         }
      }
   }

   @Subscribe
   private void onPacketReceive2(EventPacket$Receive receive) {
      Setting[] settings = new Setting[0];
      Packet packet;
      ClientboundSoundPacket packet2;
      if ((Boolean)this.fakeFlying.getValue()
         && (packet = receive.getPacket()) instanceof ClientboundSoundPacket
         && (packet2 = (ClientboundSoundPacket)packet).getSound().value().location().getPath().startsWith("item.armor.equip")) {
         receive.setCancelled(true);
      }

      if (!Globals.mc.player.isFallFlying() && !(Boolean)this.grimDisabler.getValue()) {
         this.extendingRocket = false;
         this.attachedRocketId = -1;
      } else {
         if ((Boolean)this.grimRocket.getValue()) {
            try {
               if (receive.getPacket() instanceof ClientboundPlayerPositionPacket) {
                  ElytraTweaks elytraTweaks = this;

                  for (this.shouldReleaseRocket = true; !elytraTweaks.packetQueue.isEmpty(); elytraTweaks = this) {
                     PingSpoof.receivePacketImmediate(this.packetQueue.poll());
                  }
               } else {
                  Packet packet3;
                  if ((packet3 = receive.getPacket()) instanceof ClientboundPingPacket) {
                     ClientboundPingPacket packet4 = (ClientboundPingPacket)packet3;
                     if (this.attachedRocketId != -1 && this.extendingRocket) {
                        receive.setCancelled(true);
                        this.packetQueue.add(packet4);
                        if (this.packetQueue.size() > 3) {
                           this.packetQueue.poll();
                        }

                        return;
                     }
                  }
               }
            } catch (Throwable e) {
               ILogger logger = this.getLogger();
               logger.error("Failed to handle packet", new Object[]{e});
            }
         }

         boolean flag = receive.getPacket() instanceof ClientboundPlayerPositionPacket;
         if (settings != null) {
            if (!flag) {
               return;
            }

            flag = (Boolean)this.fixRocketDesync.getValue();
         }

         if (flag) {
            Iterator it = WorldUtils.getEntities().iterator();

            while (it.hasNext()) {
               Entity entity;
               Entity entity2 = entity = (Entity)it.next();
               if (settings != null) {
                  if (!(entity2 instanceof FireworkRocketEntity)) {
                     continue;
                  }

                  entity2 = entity;
               }

               IMixinFireworkRocketEntity fireworkRocketEntity;
               Entity entity3 = (fireworkRocketEntity = (IMixinFireworkRocketEntity)entity2).getAttachedEntity();
               if (settings != null) {
                  if (entity3 == null) {
                     continue;
                  }

                  entity3 = fireworkRocketEntity.getAttachedEntity();
               }

               Entity entity4 = Globals.mc.player;
               if (settings != null) {
                  if (!entity3.equals(Globals.mc.player)) {
                     continue;
                  }

                  entity3 = entity;
                  entity4 = entity;
               }

               entity4.setRemoved(RemovalReason.DISCARDED);
               entity3.onClientRemoval();
               if (settings == null) {
                  break;
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.attachedRocketId = -1;
      this.rocketSpeedMultiplier = 1.0;
      this.vec3 = null;
      this.burstCooldown = 0;
      this.swappedChestSlot = -1;
      this.burstTicks = 0;
   }

   public ElytraTweaks() {
      super("ElytraTweaks", "Quality of life improvements for elytra flying", ModuleCategory.MOVEMENT);
      BooleanSetting setting = new BooleanSetting("OnGround", false);
      this.booleanSetting = setting.setHidden(true);
      this.chunkPosSet = new HashSet<>();
      this.packetQueue = new ArrayDeque<>();
      this.extendingRocket = false;
      this.attachedRocketId = -1;
      this.refreshLoadedChunks = false;
      this.shouldReleaseRocket = false;
      this.pendingCleanup = false;
      this.rocketSpeedMultiplier = 0.0;
      this.vec3 = null;
      this.inUpdateTick = false;
      this.lastFakeFlyTime = 0L;
      this.burstCooldown = 0;
      this.burstTicks = 0;
      this.swappedChestSlot = -1;
      this.fakeFlyingActive = false;
      this.interactionHand = null;
      INSTANCE = this;
      this.fakeFlying.addSubSettings(new Setting[]{this.burst});
      this.burst.addSubSettings(this.burst2, this.delay);
      this.rocketAcceleration.addSubSettings(this.speed, this.maxSpeed);
      this.grimDisabler.addSubSettings(this.booleanSetting, this.inventory);
      this.registerSettings(this.fixRocketDesync, this.noBounce, this.fakeFlying, this.rocketAcceleration, this.grimRocket, this.grimDisabler);
   }

   @Subscribe
   private void onPlayerUpdate2(EventPlayerUpdate event) {
      ElytraTweaks elytraTweaks = null;
      boolean flag = false;
      LocalPlayer player = event.getPlayer();
      if ((Boolean)this.grimRocket.getValue()) {
         if (this.refreshLoadedChunks) {
            this.chunkPosSet.clear();
            Iterator it = WorldUtils.getChunks().iterator();

            while (it.hasNext()) {
               LevelChunk levelChunk = (LevelChunk)it.next();
               this.chunkPosSet.add(levelChunk.getPos());
            }

            this.refreshLoadedChunks = false;
         }

         label121: {
            if (this.attachedRocketId != -1) {
               if (!player.isFallFlying() && !(Boolean)this.grimDisabler.getValue()) {
                  elytraTweaks = this;
                  this.shouldReleaseRocket = true;
                  break label121;
               }

               if (this.timer.passed(55000.0)) {
                  elytraTweaks = this;
                  this.shouldReleaseRocket = true;
                  break label121;
               }
            }

            boolean flag2 = false;
            BlockPos pos = player.blockPosition();
            Vec3 vec = player.getDeltaMovement();
            BlockPos pos2 = new BlockPos((int)(pos.getX() + vec.x * 5.0), pos.getY(), (int)(pos.getZ() + vec.z * 5.0));
            Iterator it2 = this.chunkPosSet.iterator();

            while (true) {
               if (it2.hasNext()) {
                  ChunkPos chunkPos = (ChunkPos)it2.next();
                  if (pos2.getX() < chunkPos.getMinBlockX()
                     || pos2.getX() > chunkPos.getMaxBlockX()
                     || pos2.getZ() < chunkPos.getMinBlockZ()
                     || pos2.getZ() > chunkPos.getMaxBlockZ()) {
                     continue;
                  }

                  boolean flag3;
                  flag = flag3 = true;
                  break;
               }

               flag = flag2;
               break;
            }

            if (!flag) {
               ElytraTweaks elytraTweaks2 = this;

               for (this.shouldReleaseRocket = true; !elytraTweaks2.packetQueue.isEmpty(); elytraTweaks2 = this) {
                  PingSpoof.receivePacketImmediate(this.packetQueue.poll());
               }
            }

            elytraTweaks = this;
         }

         if (elytraTweaks.shouldReleaseRocket) {
            this.extendingRocket = false;
            this.attachedRocketId = -1;
            this.removeAttachedFireworks();
            this.shouldReleaseRocket = false;
            return;
         }

         if (player.isFallFlying() || (Boolean)this.grimDisabler.getValue()) {
            Iterator it3 = WorldUtils.getEntities().iterator();

            label70:
            while (true) {
               Iterator it4 = it3;

               while (true) {
                  if (!it4.hasNext()) {
                     break label70;
                  }

                  Entity entity;
                  FireworkRocketEntity fireworkRocketEntity;
                  IMixinFireworkRocketEntity fireworkRocketEntity2;
                  if (!((entity = (Entity)it3.next()) instanceof FireworkRocketEntity)
                     || (fireworkRocketEntity2 = (IMixinFireworkRocketEntity)(fireworkRocketEntity = (FireworkRocketEntity)entity)).getAttachedEntity() == null) {
                     break;
                  }

                  if (!fireworkRocketEntity2.getAttachedEntity().equals(player)) {
                     it4 = it3;
                  } else {
                     if (this.attachedRocketId != -1) {
                        return;
                     }

                     this.attachedRocketId = fireworkRocketEntity.getId();
                     this.timer.reset();
                     it4 = it3;
                  }
               }
            }
         }
      }

      if (player.isFallFlying() && (Boolean)this.noBounce.getValue() && Globals.mc.level != null) {
         if (Globals.mc.level.clip(new ClipContext(player.position(), player.position().add(0.0, -0.05, 0.0), Block.COLLIDER, Fluid.NONE, player)).getType()
            == Type.BLOCK) {
            player.setDeltaMovement(0.0, 0.0, 0.0);
            player.stopFallFlying();
            player.connection.send(new StatusOnly(true, Globals.mc.player.horizontalCollision));
         }
      }
   }

   private void removeAttachedFireworks() {
      Setting[] settings = new Setting[0];
      Iterator it = WorldUtils.getEntities().iterator();

      label38:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            Entity entity;
            Entity entity2 = entity = (Entity)it.next();
            if (settings != null) {
               if (!(entity2 instanceof FireworkRocketEntity)) {
                  continue label38;
               }

               entity2 = entity;
            }

            IMixinFireworkRocketEntity fireworkRocketEntity;
            LivingEntity living = (fireworkRocketEntity = (IMixinFireworkRocketEntity)entity2).getAttachedEntity();
            if (settings != null) {
               if (living == null) {
                  continue label38;
               }

               living = fireworkRocketEntity.getAttachedEntity();
            }

            if (living.equals(Globals.mc.player)) {
               try {
                  Globals.mc.level.removeEntity(entity.getId(), RemovalReason.DISCARDED);
               } catch (ArrayIndexOutOfBoundsException e) {
                  this.pendingCleanup = true;
                  if (settings == null) {
                     return;
                  }
               }
               continue label38;
            }
         }

         return;
      }
   }
}
