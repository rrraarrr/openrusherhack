package org.rusherhack.mixin.mixins.common.network;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class MixinClientPacketListener {
   @Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
   private void sendChat(String str, CallbackInfo ci) {
      MixinHelper.sendChatMessage(str, ci, ClientPacketListener.class.cast(this));
   }

   @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
   private void sendCommand(String str, CallbackInfo ci) {
      MixinHelper.sendChatCommand(str, ci, ClientPacketListener.class.cast(this));
   }

   @Inject(method = "close", at = @At("HEAD"))
   private void onDisconnect(CallbackInfo ci) {
      MixinHelper.onDisconnect(1, ci);
   }

   @Inject(method = "handleSetHealth", at = @At("RETURN"))
   private void handleSetHealth(ClientboundSetHealthPacket packet, CallbackInfo ci) {
      MixinHelper.onHealthUpdate(packet.getHealth());
   }

   @WrapOperation(
      method = "handleExplosion",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
   )
   private void addExplosionParticle(
      ClientLevel clientLevel, ParticleOptions particleOptions, double d, double d2, double d3, double d4, double d5, double d6, Operation<Void> operation
   ) {
      if (MixinHelper.shouldAddExplosionEffect()) {
         operation.call(new Object[]{clientLevel, particleOptions, d, d2, d3, d4, d5, d6});
      }
   }

   @WrapOperation(
      method = "handleExplosion",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientLevel;trackExplosionEffects(Lnet/minecraft/world/phys/Vec3;FILnet/minecraft/util/random/WeightedList;)V"
      )
   )
   private void trackExplosionEffect(ClientLevel clientLevel, Vec3 vec, float f, int n, WeightedList<ExplosionParticleInfo> weightedList, Operation<Void> operation) {
      if (MixinHelper.shouldAddExplosionEffect()) {
         operation.call(new Object[]{clientLevel, vec, f, n, weightedList});
      }
   }
}
