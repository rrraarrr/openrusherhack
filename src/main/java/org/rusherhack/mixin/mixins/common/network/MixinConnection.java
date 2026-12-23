package org.rusherhack.mixin.mixins.common.network;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import org.rusherhack.mixin.MixinHelper;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Connection.class, priority = 999)
public class MixinConnection {
   @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true)
   private void preChannelRead0(ChannelHandlerContext channelHandlerContext, Packet<?> packet, CallbackInfo ci) {
      MixinHelper.onReceivePacket(packet, ci, false);
   }

   @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V", at = @At("TAIL"), cancellable = true)
   private void postChannelRead0(ChannelHandlerContext channelHandlerContext, Packet<?> packet, CallbackInfo ci) {
      MixinHelper.onReceivePacket(packet, ci, true);
   }

   @Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true)
   private void preSendPacket(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean flag, CallbackInfo ci) {
      MixinHelper.sendPacket(packet, ci, false);
   }

   @Inject(method = "sendPacket", at = @At("RETURN"), cancellable = true)
   private void postSendPacket(Packet<?> packet, ChannelFutureListener channelFutureListener, boolean flag, CallbackInfo ci) {
      MixinHelper.sendPacket(packet, ci, true);
   }

   @Inject(method = "disconnect(Lnet/minecraft/network/DisconnectionDetails;)V", at = @At("HEAD"), cancellable = true)
   private void onDisconnect(CallbackInfo ci) {
      MixinHelper.onDisconnect(0, ci);
   }

   @Redirect(method = "exceptionCaught", at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;debug(Ljava/lang/String;Ljava/lang/Throwable;)V"), require = 0)
   private void onLog(Logger logger, String str, Throwable t) {
      logger.warn(str, t);
   }
}
