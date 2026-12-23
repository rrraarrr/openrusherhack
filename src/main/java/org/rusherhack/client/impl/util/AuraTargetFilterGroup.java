package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.module.combat.Aura;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;

public final class AuraTargetFilterGroup extends CollapsibleSettingGroup {
   public final Aura aura;

   @Override
   public boolean matches(Entity entity) {
      if (entity.isAlive() && entity instanceof ArmorStand && (Boolean)this.aura.armorStands.getValue()) {
         return true;
      } else {
         Projectile projectile;
         return entity instanceof Projectile && !((projectile = (Projectile)entity) instanceof ShulkerBullet) && !(projectile instanceof LargeFireball) ? false : super.matches(entity);
      }
   }

   public AuraTargetFilterGroup(Aura aura2) {
      this.aura = aura2;
   }
}
