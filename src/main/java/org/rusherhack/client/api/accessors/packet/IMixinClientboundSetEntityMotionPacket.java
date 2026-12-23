package org.rusherhack.client.api.accessors.packet;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientboundSetEntityMotionPacket.class)
public interface IMixinClientboundSetEntityMotionPacket {
   @Accessor("movement")
   Vec3 getMotion();

   @Accessor("movement")
   @Mutable
   void setMotion(Vec3 vec);
}
