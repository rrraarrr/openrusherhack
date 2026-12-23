package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.module.movement.Speed;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class Swing extends ToggleableModule {
   private final BooleanSetting offhand = new BooleanSetting("Offhand", false);
   private boolean allowNextSwing;
   private final BooleanSetting clientSide = new BooleanSetting("ClientSide", false);
   public final NumberSetting<Float> speed = new NumberSetting<>("Speed", 1.0F, 0.1F, 2.0F).incremental(0.1F);
   public static Swing INSTANCE;
   private final BooleanSetting strict = new BooleanSetting("Strict", false);
   private final BooleanSetting noSwing = new BooleanSetting("NoSwing", true);

   public Swing() {
      super("Swing", "Modify swinging", ModuleCategory.PLAYER);
      INSTANCE = this;
      this.noSwing.addSubSettings(this.clientSide, this.strict);
      this.registerSettings(this.speed, this.noSwing, this.offhand);
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if ((Boolean)this.noSwing.getValue()) {
         Globals.mc.player.swingTime = 0;
         Globals.mc.player.swinging = false;
      }

      if ((Boolean)this.offhand.getValue()) {
         Globals.mc.player.swingingArm = InteractionHand.OFF_HAND;
      }
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      if (!(Boolean)this.clientSide.getValue() && (Boolean)this.noSwing.getValue()) {
         Packet packet;
         EventPacket$Send send2;
         if ((packet = send.getPacket()) instanceof ServerboundPlayerActionPacket
            && ((ServerboundPlayerActionPacket)packet).getAction() == Action.STOP_DESTROY_BLOCK) {
            send2 = send;
            this.allowNextSwing = true;
         } else {
            if (send.getPacket() instanceof ServerboundUseItemOnPacket || send.getPacket() instanceof ServerboundInteractPacket) {
               this.allowNextSwing = true;
            }

            send2 = send;
         }

         if (send2.getPacket() instanceof ServerboundSwingPacket) {
            if (!this.allowNextSwing || !(Boolean)this.strict.getValue()) {
               send.setCancelled(true);
               return;
            }

            this.allowNextSwing = false;
         }
      }
   }
}
