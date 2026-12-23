package org.rusherhack.client.api.accessors.packet;

import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientboundEntityEventPacket.class)
public interface IMixinClientboundEntityEventPacket {
   @Accessor("entityId")
   int getEntityId();
}
