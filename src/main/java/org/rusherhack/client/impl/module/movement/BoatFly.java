package org.rusherhack.client.impl.module.movement;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.packet.IMixinServerboundPlayerInputPacket;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventMove$Mount;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.render.EventRenderEntity;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.InputBuilder;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class BoatFly extends ToggleableModule {
   private final BooleanSetting duck = new BooleanSetting("Duck", false);
   private final NumberSetting<Float> offset = new NumberSetting<>("Offset", 0.05F, 0.0F, 1.0F).setVisibility(() -> !this.mode.getValue().equals(BoatFlyMode.GLIDE)).incremental(0.01);
   private final BooleanSetting ascending = new BooleanSetting("Ascending", true);
   private long lastLagBackTime;
   private final NumberSetting<Integer> frequency = new NumberSetting<>("Frequency", 5, 0, 20).setVisibility(() -> !this.mode.getValue().equals(BoatFlyMode.GLIDE));
   private final NumberSetting<Float> boatScale = new NumberSetting<>("BoatScale", 1.0F, 0.0F, 3.0F).incremental(0.1);
   private final Timer timer = new Timer();
   private final NumberSetting<Float> vertical = new NumberSetting<>("Vertical", 1.0F, 0.0F, 10.0F).incremental(0.1);
   private final NumberSetting<Float> glide = new NumberSetting<>("Glide", 0.1F, 0.0F, 5.0F).setVisibility(() -> this.mode.getValue().equals(BoatFlyMode.GLIDE)).incremental(0.1);
   private final NumberSetting<Integer> consecutiveLagBacks = new NumberSetting<>("ConsecutiveLagBacks", 0, 0, 5);
   private final Timer timer2 = new Timer();
   public final BooleanSetting fixYaw = new BooleanSetting("FixYaw", true);
   private final NumberSetting<Integer> frequency2 = new NumberSetting<>("Frequency", 10, 0, 20);
   private final Timer timer3 = new Timer();
   private int pauseTicksRemaining;
   private int lagBackCount;
   private final BooleanSetting antiKick = new BooleanSetting("AntiKick", true);
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 1.0F, 0.0F, 10.0F).incremental(0.1);
   private final EnumSetting<BoatFlyMode> mode = new EnumSetting<>("Mode", BoatFlyMode.GLIDE);
   public static BoatFly INSTANCE;
   private boolean scalingVehicle;
   private final BooleanSetting toggleOnDisconnect = new BooleanSetting("ToggleOnDisconnect", false);
   private final NumberSetting<Integer> ticksToPause = new NumberSetting<>("TicksToPause", 10, 0, 20);
   private boolean bobbleUp;
   private final Timer timer4 = new Timer();
   private final BooleanSetting nCP = new BooleanSetting("NCP", false);
   private int teleportId;
   private static final long j = 1000L;

   @Override
   public void onDisable() {
   }

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      Entity entity = Globals.mc.player.getControlledVehicle();
      if ((Boolean)this.nCP.getValue() && entity != null) {
         Globals.mc.player.connection.send(new ServerboundPaddleBoatPacket(false, false));
         Globals.mc.player.connection.send(new ServerboundMoveVehiclePacket(entity.position(), entity.getYRot(), entity.getXRot(), entity.onGround()));
         Globals.mc.player.connection.send(ServerboundInteractPacket.createInteractionPacket(entity, false, InteractionHand.OFF_HAND));
         ClientPacketListener clientPacketListener = Globals.mc.player.connection;
         int n = this.teleportId;
         this.teleportId++;
         clientPacketListener.send(new ServerboundAcceptTeleportationPacket(n));
      }
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      if (Globals.mc.player.getControlledVehicle() != null) {
         if (send.getPacket() instanceof ServerboundPaddleBoatPacket) {
            if (this.pauseTicksRemaining <= 0 && (Boolean)this.nCP.getValue()) {
               send.setCancelled(true);
            }
         } else {
            Packet packet;
            if ((Boolean)this.duck.getValue()
               && !InputConstants.isKeyDown(Globals.mc.getWindow(), 342)
               && !InputConstants.isKeyDown(Globals.mc.getWindow(), 346)
               && (packet = send.getPacket()) instanceof ServerboundPlayerInputPacket) {
               Input input = ((ServerboundPlayerInputPacket)packet).input();
               ((IMixinServerboundPlayerInputPacket)(Object)((ServerboundPlayerInputPacket)packet)).setInput(new InputBuilder(input).shift(false).build());
            }
         }
      }
   }

   public void scaleVehicle(PoseStack poseStack) {
      if (this.scalingVehicle) {
         float value = this.boatScale.getValue();
         poseStack.scale(value, value, value);
      }
   }

   @Subscribe
   private void onMoveMount(EventMove$Mount mount) {
      Entity entity = mount.getEntity();
      PlayerInput text = PlayerUtils.getInput();
      if ((Boolean)this.fixYaw.getValue()) {
         entity.setYRot(Globals.mc.player.getYRot());
      }

      mount.setMotion(Vec3.ZERO);
      if (this.pauseTicksRemaining > 0) {
         this.pauseTicksRemaining--;
         Globals.mc.player.connection.send(ServerboundInteractPacket.createInteractionPacket(entity, false, InteractionHand.OFF_HAND));
      } else {
         double d = 0.0;
         BoatFly boatFly;
         if (text.jumping()) {
            d = this.vertical.getValue().floatValue();
            boatFly = this;
         } else {
            if (text.sneaking() && (Boolean)this.duck.getValue()) {
               d = -this.vertical.getValue();
            }

            boatFly = this;
         }

         double[] doubles = PlayerUtils.getDirectionalSpeed(boatFly.speed.getValue().floatValue());
         double d2 = doubles[0];
         mount.setMotion(d2, d, doubles[1]);
      }
   }

   public BoatFly() {
      super("BoatFly", "Fly with boats", ModuleCategory.MOVEMENT);
      this.bobbleUp = false;
      this.lastLagBackTime = System.currentTimeMillis();
      this.scalingVehicle = false;
      INSTANCE = this;
      this.nCP.addSubSettings(this.ticksToPause, this.consecutiveLagBacks);
      this.ascending.addSubSettings(new Setting[]{this.frequency2});
      this.antiKick.addSubSettings(this.mode, this.glide, this.offset, this.frequency, this.ascending);
      this.registerSettings(this.speed, this.vertical, this.fixYaw, this.duck, this.nCP, this.antiKick, this.toggleOnDisconnect, this.boatScale);
   }

   @Subscribe(priority = -901)
   private void onMoveMount2(EventMove$Mount mount) {
      if ((Boolean)this.antiKick.getValue()) {
         PlayerInput playerInput;
         PlayerInput playerInput2;
         label57: {
            playerInput = PlayerUtils.getInput();
            Vec3 vec = mount.getMotion();
            if ((Boolean)this.ascending.getValue() && playerInput.jumping() && vec.y >= 0.0) {
               if (this.timer4.ticksPassed(this.frequency2.getValue()) && vec.y > 0.0) {
                  playerInput2 = playerInput;
                  mount.setY(-0.05);
                  this.timer4.reset();
                  break label57;
               }
            } else {
               this.timer4.reset();
            }

            playerInput2 = playerInput;
         }

         if (!playerInput2.jumping() && !playerInput.sneaking()) {
            switch ((BoatFlyMode)this.mode.getValue()) {
               case GLIDE:
                  mount.setY(-this.glide.getValue());
                  return;
               case DOWN:
                  if (this.timer.ticksPassed(this.frequency.getValue())) {
                     mount.setY(-this.offset.getValue());
                     this.timer.reset();
                     return;
                  }
                  break;
               case BOBBLE:
                  if (this.timer.ticksPassed(this.frequency.getValue())) {
                     boolean flag = !this.bobbleUp;

                     this.bobbleUp = flag;
                     float value = this.offset.getValue();
                     byte b;
                     if (this.bobbleUp) {
                        b = 1;
                     } else {
                        b = -1;
                     }

                     mount.setY(value * b);
                     this.timer.reset();
                  }
            }
         }
      }
   }

   @Subscribe(stage = Stage.ALL)
   private void onRenderEntity(EventRenderEntity event) {
      if (event.getEntity().equals(Globals.mc.player.getControlledVehicle())) {
         if (event.getStage().equals(Stage.PRE)) {
            this.scalingVehicle = true;
         } else {
            if (event.getStage().equals(Stage.POST)) {
               this.scalingVehicle = false;
            }
         }
      }
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      if ((Boolean)this.toggleOnDisconnect.getValue()) {
         this.toggle();
      }
   }

   @Override
   public void onEnable() {
      this.lagBackCount = 0;
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Entity entity;
      if ((entity = Globals.mc.player.getControlledVehicle()) != null && (Boolean)this.nCP.getValue()) {
         Packet packet;
         if ((packet = receive.getPacket()) instanceof ClientboundPlayerPositionPacket) {
            ClientboundPlayerPositionPacket packet2 = (ClientboundPlayerPositionPacket)packet;
            if (Globals.mc.player.isAlive()
               && Globals.mc.level.isLoaded(Globals.mc.player.blockPosition())
               && !(Globals.mc.screen instanceof LevelLoadingScreen)) {
               if (this.teleportId <= 0) {
                  this.teleportId = packet2.id();
                  return;
               }

               receive.setCancelled(true);
            }
         } else {
            if (receive.getPacket() instanceof ClientboundMoveVehiclePacket) {
               BoatFly boatFly;
               label40: {
                  if (this.consecutiveLagBacks.getValue() != 0) {
                     this.lagBackCount++;
                     if (System.currentTimeMillis() - this.lastLagBackTime > j) {
                        this.lastLagBackTime = System.currentTimeMillis();
                        boatFly = this;
                        break label40;
                     }

                     if (this.lagBackCount > this.consecutiveLagBacks.getValue()) {
                        this.pauseTicksRemaining = this.ticksToPause.getValue();
                        return;
                     }
                  }

                  boatFly = this;
               }

               if (boatFly.timer3.passed(650.0)) {
                  Globals.mc.player.connection.send(new ServerboundMoveVehiclePacket(entity.position(), entity.getYRot(), entity.getXRot(), entity.onGround()));
                  this.pauseTicksRemaining = this.ticksToPause.getValue();
                  this.timer3.reset();
                  return;
               }

               receive.setCancelled(true);
            }
         }
      }
   }
}
