package org.rusherhack.client;

import java.util.List;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public record PredictedPath(List<Vec3> list, HitResult hitResult) {
   public List<Vec3> getList() {
      return this.list;
   }

   public HitResult getHitResult() {
      return this.hitResult;
   }
}
