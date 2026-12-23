package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.util.FreecamInput;
import org.rusherhack.client.impl.util.FreecamPlayer;
import org.rusherhack.client.impl.util.switchmap.FreecamSwitchMap;
import org.rusherhack.client.impl.module.movement.Speed;

import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.events.client.input.EventMouse$Key;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventInteract;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.client.impl.events.game.EventEntityTurn;
import org.rusherhack.client.impl.events.game.EventPlayerDeath;
import org.rusherhack.client.impl.events.game.render.EventRenderHurtCam;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class Freecam extends ToggleableModule {
   private final BindSetting control = new BindSetting("Control", "Temporarily control the player while this key is held", NullKey.INSTANCE);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", "Rotates when you try using a block", false);
   private final BooleanSetting disableOnDmg = new BooleanSetting("DisableOnDmg", false);
   public static Freecam freecam = null;
   private FreecamPlayer freecamPlayer;
   private final BooleanSetting booleanSetting;
   public final NumberSetting<Double> speed = new NumberSetting<>("Speed", 1.0, 0.1, 10.0);
   private final KeyboardInput keyboardInput;
   private long lastRightClickTime;
   private final BooleanSetting spectate;
   private Entity entity;
   private Entity entity2;
   private final FreecamInput freecamInput;
   private static final long j = 25L;

   @Subscribe(priority = 100)
   private void onInputTick(EventInputTick event) {
      boolean flag = (Boolean)this.booleanSetting.getValue();
      LocalPlayer player = ((IKey)this.control.getValue()).isKeyDown() ? Globals.mc.player : this.freecamPlayer;
      LocalPlayer player2 = player.equals(this.freecamPlayer) ? Globals.mc.player : this.freecamPlayer;
      if (flag) {
         ChatUtils.print("ce: " + player + " nie: " + player2);
      }

      if (!(player.input instanceof KeyboardInput)) {
         if (flag) {
            ChatUtils.print("ce1 ");
         }

         player.input = this.keyboardInput;
      }

      if (player2.input instanceof KeyboardInput) {
         if (flag) {
            ChatUtils.print("nie1 ");
         }

         this.freecamInput.keyPresses = Input.EMPTY;
         player2.input = this.freecamInput;
      }
   }

   public boolean isControllingPlayer() {
      return ((IKey)this.control.getValue()).isKeyDown();
   }

   @Override
   public void onEnable() {
      if (Globals.mc.player != null && Globals.mc.level != null) {
         this.entity = Globals.mc.getCameraEntity();
         this.freecamPlayer = new FreecamPlayer();
         this.freecamPlayer.setId(-42069);
         Globals.mc.setCameraEntity(this.freecamPlayer);
         Globals.mc.level.addEntity(this.freecamPlayer);
      } else {
         this.toggle();
      }
   }

   @Subscribe(ignoreCancelled = true, priority = -50)
   private void onPacketSend(EventPacket$Send send) {
      ServerboundUseItemOnPacket packet;
      Packet packet2;
      if ((Boolean)this.rotate.getValue()
         && (packet2 = send.getPacket()) instanceof ServerboundUseItemOnPacket
         && (packet = (ServerboundUseItemOnPacket)packet2).getHitResult() != null) {
         if (System.currentTimeMillis() - this.lastRightClickTime <= j) {
            BlockHitResult hit = packet.getHitResult();
            if (!RusherHackClient.rusherHackClient.getRotationManager().isLookingAt(hit)) {
               float[] floats = RotationUtils.getRotations(hit.getLocation());
               float f = floats[0];
               Globals.mc.player.connection.send(new Rot(f, floats[1], Globals.mc.player.onGround(), Globals.mc.player.horizontalCollision));
            }
         }
      }
   }

   @Subscribe
   private void onMove(EventMove event) {
   }

   @Subscribe
   private void onMouseKey(EventMouse$Key key) {
      int action = key.getAction();
      if (action == 1) {
         action = key.getButton();
         if (action == 1) {
            this.lastRightClickTime = System.currentTimeMillis();
         }
      }
   }

   @Subscribe
   private void onInteract(EventInteract event) {
      if (event.getTargetEntity() instanceof LocalPlayer) {
         event.setCancelled(true);
      }
   }

   public Freecam() {
      super("Freecam", "Control the camera separately from the player", ModuleCategory.RENDER);
      this.spectate = new BooleanSetting("Spectate", "Lets you spectate from any entity's POV", false).onChange(a -> {
         if (this.entity2 != null) {
            Globals.mc.setCameraEntity(this.freecamPlayer);
            this.entity2 = null;
         }
      });
      BooleanSetting setting = new BooleanSetting("Debug", false);
      this.booleanSetting = setting.setHidden(true);
      this.keyboardInput = new KeyboardInput(Globals.mc.options);
      this.freecamInput = new FreecamInput();
      this.entity = null;
      this.entity2 = null;
      this.freecamPlayer = null;
      this.lastRightClickTime = 0L;
      freecam = this;
      this.registerSettings(this.speed, this.rotate, this.spectate, this.control, this.disableOnDmg, this.booleanSetting);
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.toggle();
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      this.toggle();
   }

   @Override
   public void onDisable() {
      if (Globals.mc.player != null && Globals.mc.level != null) {
         Globals.mc.setCameraEntity(this.entity);
         Globals.mc.level.removeEntity(-42069, RemovalReason.DISCARDED);
         this.freecamPlayer.remove(RemovalReason.DISCARDED);
         this.freecamPlayer = null;
         Globals.mc.player.input = this.keyboardInput;
         this.entity2 = null;
      }
   }

   @Subscribe
   private void onMouseKey2(EventMouse$Key key) {
      if ((Boolean)this.spectate.getValue()) {
         if (key.getButton() == 2) {
            int action = key.getAction();
            if (action == 1) {
               HitResult hit = Globals.mc.hitResult;
               EntityHitResult hit2;
               if (Globals.mc.hitResult instanceof EntityHitResult && !(hit2 = (EntityHitResult)hit).getEntity().equals(Globals.mc.player)) {
                  Globals.mc.setCameraEntity(this.entity2 = hit2.getEntity());
                  return;
               }

               Globals.mc.setCameraEntity(this.freecamPlayer);
               return;
            }
         }
      }
   }

   @Subscribe
   private void onEntityTurn(EventEntityTurn event) {
      if (!((IKey)this.control.getValue()).isKeyDown()) {
         event.setCancelled(true);
         this.freecamPlayer.turn(event.getYRot(), event.getXRot());
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((Boolean)this.disableOnDmg.getValue()
         && (packet = receive.getPacket()) instanceof ClientboundDamageEventPacket
         && ((ClientboundDamageEventPacket)packet).entityId() == Globals.mc.player.getId()) {
         this.toggle();
      }
   }

   @Subscribe(stage = Stage.ALL)
   private void onRender2D(EventRender2D event) {
      if (Globals.mc.player != null && this.entity2 == null) {
         switch (FreecamSwitchMap.ints[event.getStage().ordinal()]) {
            case 1:
               Globals.mc.setCameraEntity(Globals.mc.player);
               return;
            case 2:
            case 3:
               Globals.mc.setCameraEntity(this.freecamPlayer);
         }
      }
   }

   @Subscribe
   private void onPlayerDeath(EventPlayerDeath event) {
      this.toggle();
   }

   @Subscribe
   private void onRenderHurtCam(EventRenderHurtCam event) {
      event.setCancelled(true);
   }
}
