package org.rusherhack.client.impl.gui.component;
import org.rusherhack.client.impl.setting.BackgroundParticlesOption;
import org.rusherhack.client.impl.util.enums.ParticlePhysicsMode;

import org.rusherhack.core.utils.MathUtils;

public final class BackgroundParticle {
   public final BackgroundParticlesOption backgroundParticlesOption;
   public BackgroundParticleNode position;
   public BackgroundParticleNode velocity;
   public double speed;
   public double targetSpeed;

   public void updatePosition(long l, float f) {
      if (this.position.x < 0.0) {
         this.position.x = 1000.0;
      }

      if (this.position.y < 0.0) {
         this.position.y = 1000.0;
      }

      if (this.position.x > 1000.0) {
         this.position.x = 0.0;
      }

      if (this.position.y > 1000.0) {
         this.position.y = 0.0;
      }

      long l2 = System.currentTimeMillis() - l;
      double d = this.speed / 50.0 * l2;
      this.position = new BackgroundParticleNode(this.position.x % 1001.0, this.position.y % 1001.0);
      this.position = this.position.add(this.velocity.scale(d));
      this.speed = MathUtils.interpolate(this.targetSpeed, this.speed, f);
   }

   public void update(int n, int n2, float f) {
      if (this.backgroundParticlesOption.mode.getValue().equals(ParticlePhysicsMode.REPEL)) {
         BackgroundParticleNode backgroundParticleNode = this.backgroundParticlesOption.toScreenPos(this.position);
         double d = backgroundParticleNode.x;
         double d2 = backgroundParticleNode.y;
         double d3 = n - d;
         double d4 = n2 - d2;
         double d5;
         if ((d5 = this.backgroundParticlesOption.toScreenPos(this.position).distance(new BackgroundParticleNode(n, n2))) > this.backgroundParticlesOption.repelRadius.getValue().floatValue()) {
            this.updatePosition(this.backgroundParticlesOption.lastUpdateTime, f);
            return;
         }

         BackgroundParticleNode backgroundParticleNode2 = new BackgroundParticleNode(d3 / d5, d4 / d5).scale(-1.0);
         this.speed = this.speed * this.backgroundParticlesOption.repelForce.getValue().floatValue();
         this.velocity = backgroundParticleNode2;
      }

      this.updatePosition(this.backgroundParticlesOption.lastUpdateTime, f);
   }

   public BackgroundParticle setTargetSpeed(double d) {
      this.targetSpeed = d;
      return this;
   }

   public BackgroundParticle setVelocity(BackgroundParticleNode backgroundParticleNode) {
      this.velocity = backgroundParticleNode;
      return this;
   }

   public BackgroundParticle(BackgroundParticlesOption backgroundParticlesOption2, BackgroundParticleNode backgroundParticleNode) {
      this.backgroundParticlesOption = backgroundParticlesOption2;
      this.position = backgroundParticleNode;
   }
}
