package org.rusherhack.mixin.mixins.common.entity;

import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class MixinAbstractClientPlayer {
   @Shadow
   @Nullable
   protected abstract PlayerInfo getPlayerInfo();

   @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
   private void getPlayerSkin(CallbackInfoReturnable<PlayerSkin> cir) {
      MixinHelper.getPlayerSkin(cir, AbstractClientPlayer.class.cast(this), this.getPlayerInfo());
   }
}
