package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.module.client.ColorsModule;
import org.rusherhack.client.impl.module.render.ESP;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.utils.EntityUtils;

public final class EspEntityTarget implements IEspTarget {
   public final ESP eSP;
   private final Entity entity;

   @Override
   public Vec3 getCenter() {
      return EntityUtils.interpolateEntityVec(this.entity, Globals.mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
   }

   @Override
   public AABB getBox() {
      AABB box = this.entity.getBoundingBox().move(-this.entity.getX(), -this.entity.getY(), -this.entity.getZ());
      Entity entity2 = this.entity;
      LivingEntity living;
      if (this.entity instanceof LivingEntity && (living = (LivingEntity)entity2).isSleeping()) {
         box = living.getLocalBoundsForPose(Pose.STANDING);
      }

      double[] doubles = EntityUtils.interpolateEntityPosition(this.entity, Globals.mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
      double d = doubles[0];
      return box.move(d, doubles[1], doubles[2]);
   }

   public EspEntityTarget(ESP esp, Entity entity2) {
      this.eSP = esp;
      this.entity = entity2;
   }

   @Override
   public String getName() {
      return EntityUtils.getNameForEntity(this.entity);
   }

   @Override
   public int getColor() {
      return ColorsModule.INSTANCE.getEntityColor(this.entity, this.eSP.colorMode2.getValue()).getRGB();
   }

   public Entity getEntity() {
      return this.entity;
   }
}
