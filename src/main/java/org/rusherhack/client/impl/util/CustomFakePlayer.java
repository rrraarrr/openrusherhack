package org.rusherhack.client.impl.util;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.FakePlayerEntity;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.impl.events.game.EventPlayerRespawn;

public final class CustomFakePlayer extends FakePlayerEntity {
   public int invulnerableTicks;
   public Vec3 spawnPos;

   @Override
   public void setHealth(float f) {
      if (this.invulnerableTicks <= 0 || !(f < this.getHealth())) {
         if (f < this.getHealth()) {
            this.invulnerableTicks = 10;
         }

         if (f <= 0.0F) {
            RusherHackClient.eventBus.post(new EventPlayerRespawn(this));
            Globals.mc.particleEngine.createTrackingEmitter(this, ParticleTypes.TOTEM_OF_UNDYING, 30);
            Globals.mc.level.playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.TOTEM_USE, this.getSoundSource(), 1.0F, 1.0F, false);
            super.setHealth(1.0F);
            this.setAbsorptionAmount(8.0F);
            this.removeAllEffects();
            this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
            this.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 900, 1));
         } else {
            super.setHealth(f);
         }
      }
   }

   public CustomFakePlayer(@Nullable Player player, String str) {
      super(player, str);
      this.setCustom(true);
      this.spawnPos = this.position();
   }
}
