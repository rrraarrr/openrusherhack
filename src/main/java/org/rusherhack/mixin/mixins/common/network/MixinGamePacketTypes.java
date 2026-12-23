package org.rusherhack.mixin.mixins.common.network;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.GamePacketTypes;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GamePacketTypes.class)
public class MixinGamePacketTypes {
   @Inject(method = "createClientbound", at = @At("RETURN"))
   private static <T extends Packet<ClientGamePacketListener>> void createClientbound(String str, CallbackInfoReturnable<PacketType<T>> cir) {
      PacketType packetType = (PacketType)cir.getReturnValue();
      MixinHelper.onRegisterPacket(PacketFlow.CLIENTBOUND, packetType);
   }

   @Inject(method = "createServerbound", at = @At("RETURN"))
   private static <T extends Packet<ServerGamePacketListener>> void createServerbound(String str, CallbackInfoReturnable<PacketType<T>> cir) {
      PacketType packetType = (PacketType)cir.getReturnValue();
      MixinHelper.onRegisterPacket(PacketFlow.SERVERBOUND, packetType);
   }
}
