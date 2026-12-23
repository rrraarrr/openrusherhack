package org.rusherhack.client.impl.events.game.render;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import org.rusherhack.core.event.stage.Stage;

public final class EventCameraSetup extends EventCameraBase {
   private Entity entity;

   public Entity getEntity() {
      return this.entity;
   }

   public EventCameraSetup(Camera camera, Entity entity2) {
      super(camera);
      this.entity = entity2;
   }

   public void setEntity(Entity entity2) {
      this.entity = entity2;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }
}
