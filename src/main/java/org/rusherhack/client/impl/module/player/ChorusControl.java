package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.module.render.Tracers;

import java.awt.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class ChorusControl extends ToggleableModule {
   private final BooleanSetting others = new BooleanSetting("Others", false);
   private final BooleanSetting box = new BooleanSetting("Box", true);
   private BlockPos blockPos;
   private ClientboundPlayerPositionPacket clientboundPlayerPositionPacket;
   private final BooleanSetting tracer = new BooleanSetting("Tracer", false);
   private boolean delayingTeleport;
   private final ColorSetting color = new ColorSetting("Color", Color.GREEN);
   private final BindSetting accept = new BindSetting("Accept", new KeyboardKey(257));

   @Subscribe(stage = Stage.ALL)
   private void onUpdate(EventUpdate event) {
      if (event.getStage() == Stage.ON) {
         if (Globals.mc.player.getUseItem().is(Items.CHORUS_FRUIT) && Globals.mc.player.getTicksUsingItem() > 15) {
            this.delayingTeleport = true;
         }

         if (this.delayingTeleport && this.clientboundPlayerPositionPacket != null && ((IKey)this.accept.getValue()).isKeyDown()) {
            Globals.mc.player.connection.handleMovePlayer(this.clientboundPlayerPositionPacket);
            this.delayingTeleport = false;
            this.clientboundPlayerPositionPacket = null;
            return;
         }
      } else if (Globals.mc.level == null) {
         this.delayingTeleport = false;
         this.clientboundPlayerPositionPacket = null;
         this.blockPos = null;
      }
   }

   @Override
   public void onDisable() {
      if (this.delayingTeleport || this.clientboundPlayerPositionPacket != null) {
         if (this.clientboundPlayerPositionPacket != null && Globals.mc.player != null) {
            Globals.mc.player.connection.handleMovePlayer(this.clientboundPlayerPositionPacket);
         }

         this.delayingTeleport = false;
         this.clientboundPlayerPositionPacket = null;
      }

      this.blockPos = null;
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      if (this.delayingTeleport && (send.getPacket() instanceof ServerboundAcceptTeleportationPacket || send.getPacket() instanceof ServerboundMovePlayerPacket)) {
         send.setCancelled(true);
      }
   }

   public ChorusControl() {
      super("ChorusControl", "Know where chorus fruit will teleport you", ModuleCategory.PLAYER);
      this.registerSettings(this.accept, this.others, this.box, this.tracer, this.color);
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      IRenderer3D renderer = event.getRenderer();
      renderer.begin(event.getMatrixStack());
      int n = ColorUtils.transparency(this.color.getValueRGB(), 64);
      if ((Boolean)this.others.getValue() && this.blockPos != null) {
         renderer.drawBox(this.blockPos, true, true, n);
      }

      if (this.clientboundPlayerPositionPacket != null) {
         Vec3 vec = this.clientboundPlayerPositionPacket.change().position();
         if ((Boolean)this.box.getValue()) {
            renderer.drawBox(vec.x, vec.y, vec.z, 1.0, 2.0, 1.0, true, true, n);
         }

         if ((Boolean)this.tracer.getValue()) {
            renderer.setLineWidth(Tracers.INSTANCE.thickness.getValue());
            renderer.drawLine(Tracers.getCameraLookPoint(), vec.add(0.5, 1.0, 0.5), n);
         }
      }

      renderer.end();
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundPlayerPositionPacket) {
         ClientboundPlayerPositionPacket packet2 = (ClientboundPlayerPositionPacket)packet;
         if (this.delayingTeleport) {
            this.clientboundPlayerPositionPacket = packet2;
            receive.setCancelled(true);
            return;
         }
      } else {
         Packet packet3;
         if ((packet3 = receive.getPacket()) instanceof ClientboundSoundPacket) {
            ClientboundSoundPacket packet4 = (ClientboundSoundPacket)packet3;
            if ((Boolean)this.others.getValue()) {
               if (packet4.getSound().value() == SoundEvents.CHORUS_FRUIT_TELEPORT) {
                  BlockPos pos;
                  if (RotationHelper.distanceToPlayer(pos = new BlockPos((int)packet4.getX(), (int)packet4.getY(), (int)packet4.getZ())) <= 1.0F) {
                     return;
                  }

                  this.blockPos = pos;
                  return;
               }

               return;
            }
         }

         Packet packet5;
         if ((packet5 = receive.getPacket()) instanceof ClientboundTeleportEntityPacket) {
            ClientboundTeleportEntityPacket packet6 = (ClientboundTeleportEntityPacket)packet5;
            Entity entity;
            if ((Boolean)this.others.getValue()
               && this.blockPos != null
               && (entity = Globals.mc.level.getEntity(packet6.id())) != null
               && Math.sqrt(entity.distanceToSqr(this.blockPos.getX(), this.blockPos.getY(), this.blockPos.getZ())) <= 1.0) {
               this.blockPos = null;
            }
         }
      }
   }
}
