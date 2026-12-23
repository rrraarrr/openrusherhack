package org.rusherhack.client.impl.manager;

import org.rusherhack.core.logging.ILog;
import org.rusherhack.core.notification.NotificationType;

public final class NotificationLogSink implements ILog {
   private final NotificationManager notificationManager;

   @Override
   public void debug(String str) {
      this.notificationManager.send(NotificationType.DEBUG, str);
   }

   @Override
   public void warn(String str) {
      this.notificationManager.send(NotificationType.WARNING, str);
   }

   @Override
   public void error(String str) {
      this.notificationManager.send(NotificationType.ERROR, str);
   }

   public NotificationLogSink(NotificationManager notificationManager2) {
      this.notificationManager = notificationManager2;
   }

   @Override
   public void info(String str) {
      this.notificationManager.send(NotificationType.INFO, str);
   }
}
