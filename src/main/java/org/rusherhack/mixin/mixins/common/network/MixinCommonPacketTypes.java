package org.rusherhack.mixin.mixins.common.network;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.CommonPacketTypes;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CommonPacketTypes.class)
public class MixinCommonPacketTypes {
   @Inject(method = "createClientbound", at = @At("RETURN"))
   private static <T extends Packet<ClientCommonPacketListener>> void createClientbound(String str, CallbackInfoReturnable<PacketType<T>> cir) {
      PacketType packetType = (PacketType)cir.getReturnValue();
      MixinHelper.onRegisterPacket(PacketFlow.CLIENTBOUND, packetType);
   }

   @Inject(method = "createServerbound", at = @At("RETURN"))
   private static <T extends Packet<ServerCommonPacketListener>> void createServerbound(String str, CallbackInfoReturnable<PacketType<T>> cir) {
      PacketType packetType = (PacketType)cir.getReturnValue();
      MixinHelper.onRegisterPacket(PacketFlow.SERVERBOUND, packetType);
   }
}
