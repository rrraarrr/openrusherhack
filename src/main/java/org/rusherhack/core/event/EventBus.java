package org.rusherhack.core.event;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Objects;
import org.rusherhack.core.event.listener.EventListener;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.MethodSubscriber;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.event.subscribe.SubscriberBase;
import org.rusherhack.core.event.type.Event;

public final class EventBus implements IEventBus {
   private final IdentityHashMap<Class<? extends Event>, SubscriberBase[]> subscribers = new IdentityHashMap<>();

   @Override
   public void post(Event event, Runnable task) {
      SubscriberBase[] subscriberBases;
      if ((subscriberBases = this.subscribers.get(event.getClass())) != null) {
         SubscriberBase[] subscriberBases2 = subscriberBases;
         int n = subscriberBases.length;

         for (int i = 0; i < n; i++) {
            SubscriberBase subscriberBase;
            if ((subscriberBase = subscriberBases2[i]).shouldInvoke(event)) {
               subscriberBase.invoke(event);
               task.run();
            }
         }
      }
   }

   @Override
   public void post(Event event) {
      SubscriberBase[] subscriberBases;
      if ((subscriberBases = this.subscribers.get(event.getClass())) != null) {
         SubscriberBase[] subscriberBases2 = subscriberBases;
         int n = subscriberBases.length;

         for (int i = 0; i < n; i++) {
            SubscriberBase subscriberBase;
            if ((subscriberBase = subscriberBases2[i]).shouldInvoke(event)) {
               subscriberBase.invoke(event);
            }
         }
      }
   }

   @Override
   public void post(Event event, Runnable task, Stage stage) {
      event.setStage(stage);
      this.post(event, task);
   }

   @Override
   public void post(Event event, Stage stage) {
      event.setStage(stage);
      this.post(event);
   }

   @Override
   public void unsubscribe(Object obj) {
      Iterator it = this.subscribers.keySet().iterator();

      while (it.hasNext()) {
         Class cls = (Class)it.next();
         SubscriberBase[] subscriberBases = Arrays.stream(this.subscribers.get(cls)).filter(a -> {
            SubscriberBase subscriberBase = a;
            if (!Objects.equals(subscriberBase.getClassObject(), obj)) {
               return true;
            } else {
               return false;
            }
         }).toArray(SubscriberBase[]::new);
         this.subscribers.put(cls, subscriberBases);
      }
   }

   public void clear() {
      this.subscribers.clear();
   }

   @Override
   public void subscribe(Object obj) {
      boolean flag = false;
      boolean flag2;
      Class cls = (flag2 = obj instanceof Class) ? (Class)obj : obj.getClass();
      Class<Event> cls2 = cls;

      boolean flag3;
      while (cls2 != null) {
         Method[] methods;
         int n = (methods = cls.getDeclaredMethods()).length;
         int n2;
         int n3 = n2 = 0;

         while (true) {
            label109: {
               if (n3 >= n) {
                  flag3 = flag2;
                  break;
               }

               Method method;
               flag3 = (method = methods[n2]).isAnnotationPresent(Subscribe.class);
               if (flag) {
                  break;
               }

               if (!flag) {
                  if (!flag3) {
                     if (!flag) {
                        break label109;
                     }

                  }

                  flag3 = Modifier.isStatic(method.getModifiers());
               }

               boolean flag4 = flag3;
               label90:
               if (flag2 == flag4 || flag) {
                  Class[] classArray;
                  Class[] classArray2 = classArray = method.getParameterTypes();
                  if (!flag) {
                     int n4 = classArray2.length;
                     if (n4 < 1 && !flag) {
                        break label90;
                     }

                     classArray2 = classArray;
                  }

                  Class cls3 = classArray2[0];
                  cls2 = Event.class;
                  Class cls4 = cls3;
                  if (!flag) {
                     if (!Event.class.isAssignableFrom(cls3) && !flag) {
                        break label90;
                     }

                     cls2 = cls3;
                     cls4 = Event.class;
                  }

                  Class cls5 = cls2.asSubclass(cls4);

                  try {
                     label83: {
                        EventBus event;
                        Subscribe subscribe = method.getAnnotation(Subscribe.class);
                        MethodSubscriber methodSubscriber = new MethodSubscriber(obj, subscribe, method);
                        IdentityHashMap identityHashMap = this.subscribers;
                        cls4 = cls5;
                        if (!flag) {
                           boolean flag5 = this.subscribers.containsKey(cls5);
                           event = this;
                           if (!flag5) {
                              this.subscribers.put(cls5, new SubscriberBase[]{methodSubscriber});
                              event = this;
                              if (!flag) {
                                 break label83;
                              }
                           }

                           identityHashMap = event.subscribers;
                           cls4 = cls5;
                        }

                        SubscriberBase[] subscriberBases;
                        SubscriberBase[] subscriberBases2 = subscriberBases = (SubscriberBase[])identityHashMap.get(cls4);
                        int n5 = subscriberBases2.length;
                        int n6 = n5 + 1;
                        SubscriberBase[] subscriberBases3;
                        (subscriberBases3 = Arrays.copyOf(subscriberBases2, n6))[subscriberBases.length] = methodSubscriber;
                        event = this;
                        this.subscribers.put(cls5, subscriberBases3);
                     }

                     SubscriberBase[] subscriberBases4 = this.subscribers.get(cls5);
                     Comparator<SubscriberBase> comparator = (a, b) -> {
                        SubscriberBase subscriberBase = b;
                        SubscriberBase subscriberBase2 = a;
                        return Integer.compare(subscriberBase.getPriority(), subscriberBase2.getPriority());
                     };
                     Arrays.sort(subscriberBases4, comparator);
                  } catch (Throwable e) {
                     String str = flag2 ? cls.getName() : obj.getClass().getName();
                     System.out.println("Failed to register subscriber " + str + " for event " + cls5.getName());
                     e.printStackTrace();
                  }
               }
            }

            n3 = ++n2;
         }

         label102: {
            if (!flag) {
               if (flag3) {
                  break label102;
               }

               flag3 = obj instanceof EventListener;
            }

            if (flag3) {
               cls2 = cls = cls.getSuperclass();
               continue;
            }
         }

         cls2 = cls = null;
      }
   }
}
