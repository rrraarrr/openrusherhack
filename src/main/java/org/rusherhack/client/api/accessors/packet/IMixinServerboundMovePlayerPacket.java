package org.rusherhack.client.api.accessors.packet;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerboundMovePlayerPacket.class)
public interface IMixinServerboundMovePlayerPacket {
   @Accessor("x")
   @Mutable
   void setX(double d);

   @Accessor("y")
   @Mutable
   void setY(double d);

   @Accessor("z")
   @Mutable
   void setZ(double d);

   @Accessor("yRot")
   @Mutable
   void setYaw(float f);

   @Accessor("xRot")
   @Mutable
   void setPitch(float f);

   @Accessor("onGround")
   @Mutable
   void setOnGround(boolean flag);
}
