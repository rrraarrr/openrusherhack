package org.rusherhack.client.api.accessors.entity;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LocalPlayer.class)
public interface IMixinLocalPlayer {
   @Accessor("xLast")
   double getLastX();

   @Accessor("yLast")
   double getLastY();

   @Accessor("zLast")
   double getLastZ();

   @Accessor("lastOnGround")
   boolean wasLastOnGround();

   @Accessor("jumpRidingScale")
   void setJumpRidingScale(float f);

   @Accessor("usingItemHand")
   InteractionHand getUsingItemHand();

   @Accessor("lastSentInput")
   void setLastSentInput(Input input);

   @Invoker("sendPosition")
   void invokeSendPosition();

   @Invoker("canStartSprinting")
   boolean invokeCanStartSprinting();

   @Invoker("modifyInput")
   Vec2 rh_invokeModifyInput(Vec2 vec2);
}
