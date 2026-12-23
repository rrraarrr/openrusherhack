package org.rusherhack.client.impl.util;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.core.interfaces.INamed;

public interface IEspTarget extends INamed {
   Vec3 getCenter();

   AABB getBox();

   int getColor();
}
