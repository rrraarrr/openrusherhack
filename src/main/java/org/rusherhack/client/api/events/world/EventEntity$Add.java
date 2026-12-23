package org.rusherhack.client.api.events.world;

import net.minecraft.world.entity.Entity;
import org.rusherhack.core.event.stage.Stage;

public final class EventEntity$Add extends EventEntity {
   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public EventEntity$Add(Entity entity) {
      super(entity);
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.POST;
   }
}
