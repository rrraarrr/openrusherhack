package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.module.movement.Sprint;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class AntiHunger extends ToggleableModule {
   private boolean wasOnGround;
   private final BooleanSetting ground = new BooleanSetting("Ground", true);
   private final BooleanSetting sprint = new BooleanSetting("Sprint", true);
   private final BooleanSetting elytraCheck = new BooleanSetting("ElytraCheck", false);

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundPlayerCommandPacket) {
         ServerboundPlayerCommandPacket packet2 = (ServerboundPlayerCommandPacket)packet;
         if ((Boolean)this.sprint.getValue()
            && !Globals.mc.player.isInWater()
            && (packet2.getAction() == Action.START_SPRINTING || packet2.getAction() == Action.STOP_SPRINTING)) {
            send.setCancelled(true);
         }
      }
   }

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if ((Boolean)this.ground.getValue()) {
         if (!(Boolean)this.elytraCheck.getValue() || !Globals.mc.player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
            if (!Globals.mc.options.keyAttack.isDown() || Globals.mc.hitResult == null || !Globals.mc.hitResult.getType().equals(Type.BLOCK)) {
               boolean flag = event.isOnGround();
               if (this.wasOnGround && flag && PlayerUtils.getFallDistance() < 3.0F) {
                  event.setOnGround(false);
               }

               this.wasOnGround = flag;
            }
         }
      }
   }

   public AntiHunger() {
      super("AntiHunger", "Reduces hunger loss", ModuleCategory.MISC);
      this.wasOnGround = false;
      this.registerSettings(this.elytraCheck, this.ground, this.sprint);
   }
}
