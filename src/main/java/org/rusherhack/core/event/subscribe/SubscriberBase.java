package org.rusherhack.core.event.subscribe;

import org.rusherhack.core.event.listener.EventListener;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.Event;
import org.rusherhack.core.event.type.EventCancellable;

public abstract class SubscriberBase {
   private final int priority;
   private final boolean ignoreCancelled;
   private Stage stage;
   private final EventListener eventListener;
   private final Object classObject;
   private final boolean isEventListener;

   public SubscriberBase(Object obj, Subscribe subscribe) {
      this.classObject = obj;
      SubscriberBase subscriberBase;
      if (obj instanceof EventListener) {
         this.eventListener = (EventListener)obj;
         subscriberBase = this;
         this.isEventListener = true;
      } else {
         subscriberBase = this;
         this.eventListener = null;
         this.isEventListener = false;
      }

      this.priority = subscribe.priority();
      this.ignoreCancelled = subscribe.ignoreCancelled();
      this.stage = subscribe.stage();
   }

   public boolean shouldInvoke(Event event) {
      if (this.ignoreCancelled) {
         EventCancellable event2;
         if (event instanceof EventCancellable && (event2 = (EventCancellable)event).isCancelled()) {
            return false;
         }
      }

      Stage stage2 = event.getStage();
      if (this.stage == Stage.DEFAULT) {
         this.stage = event.getPreferredStage();
      }

      if (this.stage != Stage.ALL && stage2 != Stage.ALL && stage2 != this.stage) {
         return false;
      }

      if (this.isEventListener) {
         return this.eventListener.isListening();
      }

      return true;
   }

   public int getPriority() {
      return this.priority;
   }

   public Object getClassObject() {
      return this.classObject;
   }

   public abstract void invoke(Event event);

   public boolean shouldIgnoreCancelledEvents() {
      return this.ignoreCancelled;
   }
}
