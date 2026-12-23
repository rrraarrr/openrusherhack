package org.rusherhack.client.api.events.player;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventInteract extends EventCancellable {
   private final Entity entity;
   private final InteractionHand interactionHand;
   private boolean cancelled;
   private final EntityHitResult entityHitResult;
   private final EventInteract$Action action;

   public EntityHitResult getHitResult() {
      return this.entityHitResult;
   }

   public boolean isUsingSecondaryAction() {
      return this.cancelled;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }

   public void setUsingSecondaryAction(boolean flag) {
      this.cancelled = flag;
   }

   public EventInteract$Action getAction() {
      return this.action;
   }

   public EventInteract(Entity entity2, InteractionHand hand, boolean flag, EventInteract$Action action2, EntityHitResult hit) {
      this.entity = entity2;
      this.interactionHand = hand;
      this.cancelled = flag;
      this.action = action2;
      this.entityHitResult = hit;
   }

   public Entity getTargetEntity() {
      return this.entity;
   }

   public InteractionHand getHand() {
      return this.interactionHand;
   }
}
