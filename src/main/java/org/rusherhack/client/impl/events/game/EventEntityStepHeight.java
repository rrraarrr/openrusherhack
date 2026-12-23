package org.rusherhack.client.impl.events.game;

import net.minecraft.world.entity.LivingEntity;
import org.rusherhack.core.event.stage.Stage;

public final class EventEntityStepHeight extends EventEntityStep {
   public EventEntityStepHeight(LivingEntity living, float f) {
      super(living, f);
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.ON;
   }

   public void setStepHeight(float f) {
      super.stepHeight = f;
   }
}
