package org.rusherhack.client.impl.gui.component;
import org.rusherhack.client.impl.module.misc.PingSpoof;
import org.rusherhack.client.impl.module.world.AirPlace;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import org.rusherhack.client.api.accessors.packet.IMixinServerboundUseItemOnPacket;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.core.event.listener.EventListener;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class AirPlaceHandler implements EventListener {
   public final AirPlace airPlace;

   @Override
   public boolean isListening() {
      return this.airPlace.pendingPlace;
   }

   @Subscribe(stage = Stage.POST, priority = 9999, ignoreCancelled = true)
   private void onPacketSend(EventPacket$Send send) {
      if (send.getPacket() instanceof ServerboundUseItemOnPacket) {
         PingSpoof.sendPacketImmediate(new ServerboundPlayerActionPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
         this.airPlace.pendingPlace = false;
      }
   }

   public AirPlaceHandler(AirPlace airPlace2) {
      this.airPlace = airPlace2;
   }

   @Subscribe(stage = Stage.PRE, priority = -9999, ignoreCancelled = true)
   private void onPacketSend2(EventPacket$Send send) {
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundUseItemOnPacket) {
         ServerboundUseItemOnPacket packet2 = (ServerboundUseItemOnPacket)packet;
         PingSpoof.sendPacketImmediate(new ServerboundPlayerActionPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
         InteractionHand hand = packet2.getHand().equals(InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
         ((IMixinServerboundUseItemOnPacket)packet2).setHand(hand);
      }
   }
}
