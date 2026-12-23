package org.rusherhack.client.impl.util.switchmap;

import org.rusherhack.core.notification.NotificationType;

public final class NotificationManagerSwitchMap {
   public static final int[] ints = new int[NotificationType.values().length];

   static {
      try {
         ints[NotificationType.INFO.ordinal()] = 1;
      } catch (NoSuchFieldError e) {
      }

      try {
         ints[NotificationType.HINT.ordinal()] = 2;
      } catch (NoSuchFieldError e2) {
      }

      try {
         ints[NotificationType.WARNING.ordinal()] = 3;
      } catch (NoSuchFieldError e3) {
      }

      try {
         ints[NotificationType.ERROR.ordinal()] = 4;
      } catch (NoSuchFieldError e4) {
      }

      try {
         ints[NotificationType.DEBUG.ordinal()] = 5;
      } catch (NoSuchFieldError e5) {
      }
   }
}
