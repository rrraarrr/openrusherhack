package org.rusherhack.client.api.system;

import net.minecraft.world.entity.Entity;

public interface Entities {
   boolean isProjectileEntity(Entity entity);

   boolean isHostileMob(Entity entity);

   boolean isPassiveMob(Entity entity);

   boolean isVehicleEntity(Entity entity);

   boolean isNeutralMob(Entity entity);
}
