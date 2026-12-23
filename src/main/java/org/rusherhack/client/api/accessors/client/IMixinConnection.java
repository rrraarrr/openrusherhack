package org.rusherhack.client.api.accessors.client;

import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Connection.class)
public interface IMixinConnection {
   @Accessor("channel")
   Channel getChannel();

   @Invoker("doSendPacket")
   void invokeDoSendPacket(Packet<?> packet, @Nullable ChannelFutureListener channelFutureListener, boolean flag);

   @Invoker("channelRead0")
   void invokeChannelRead0(ChannelHandlerContext channelHandlerContext, Packet<?> packet);

   @Invoker("genericsFtw")
   static <T extends PacketListener> void invokeGenericsFtw(Packet<T> packet, PacketListener packetListener) {
   }
}
