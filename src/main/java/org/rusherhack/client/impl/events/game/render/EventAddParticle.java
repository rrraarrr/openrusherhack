package org.rusherhack.client.impl.events.game.render;

import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import org.jetbrains.annotations.Nullable;

public final class EventAddParticle extends EventParticleBase {
   private final double z;
   private final double y;
   @Nullable
   private final ParticleOptions particleOptions;
   @Nullable
   private final Particle particle;
   private final double x;

   public double getZ() {
      return this.z;
   }

   public Particle getParticle() {
      return this.particle;
   }

   public ParticleOptions getParticleOptions() {
      return this.particleOptions;
   }

   public EventAddParticle(Particle particle2, double d, double d2, double d3) {
      this.particleOptions = null;
      this.particle = particle2;
      this.x = d;
      this.y = d2;
      this.z = d3;
   }

   public EventAddParticle(ParticleOptions particleOptions2, double d, double d2, double d3) {
      this.particleOptions = particleOptions2;
      this.particle = null;
      this.x = d;
      this.y = d2;
      this.z = d3;
   }

   public double getX() {
      return this.x;
   }

   public double getY() {
      return this.y;
   }
}
