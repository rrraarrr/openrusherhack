package org.rusherhack.client.impl.events.game;

import net.minecraft.world.entity.LivingEntity;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.Event;
import org.rusherhack.core.setting.Setting;

public class EventEntityStep extends Event {
   public float stepHeight;
   public final LivingEntity entity;

   public float getStepHeight() {
      return this.stepHeight;
   }

   public EventEntityStep(LivingEntity living, float f) {
      super();

      this.entity = living;
      this.stepHeight = f;
   }

   public LivingEntity getEntity() {
      return this.entity;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }
}
