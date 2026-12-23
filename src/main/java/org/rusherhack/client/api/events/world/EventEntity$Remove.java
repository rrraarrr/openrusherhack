package org.rusherhack.client.api.events.world;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.rusherhack.core.event.stage.Stage;

public final class EventEntity$Remove extends EventEntity {
   private final RemovalReason removalReason;

   public RemovalReason getReason() {
      return this.removalReason;
   }

   public EventEntity$Remove(Entity entity, RemovalReason removalReason2) {
      super(entity);

      this.removalReason = removalReason2;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }
}
