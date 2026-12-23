package org.rusherhack.core.event;

import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.Event;

public interface IEventBus {
   void post(Event event, Runnable task, Stage stage);

   void unsubscribe(Object obj);

   void post(Event event, Stage stage);

   void subscribe(Object obj);

   void post(Event event, Runnable task);

   void post(Event event);
}
