package org.rusherhack.core.notification;

public interface INotifiable {
   void sendNotification(NotificationType notificationType, String str);

   void sendNotification(NotificationType notificationType, String str, int n);
}
