package org.rusherhack.mixin.mixins.common.render;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.phys.AABB;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class MixinParticleEngine {
   @Shadow
   protected ClientLevel level;

   @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
   public void createParticle(
      ParticleOptions particleOptions, double d, double d2, double d3, double d4, double d5, double d6, CallbackInfoReturnable<Particle> cir
   ) {
      MixinHelper.addParticle(particleOptions, d, d2, d3, cir);
   }

   @Inject(method = "add", at = @At("HEAD"), cancellable = true)
   public void add(Particle particle, CallbackInfo ci) {
      AABB box = particle.getBoundingBox();
      double d = box.maxX - (box.maxX - box.minX) / 2.0;
      double d2 = box.maxZ - (box.maxZ - box.minZ) / 2.0;
      MixinHelper.addParticle(particle, d, box.minY, d2, ci);
   }
}
