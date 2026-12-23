package org.rusherhack.core.notification.type;

import org.rusherhack.core.notification.NotificationType;

public abstract class Notification {
   private final String text;
   private final NotificationType notificationType;
   private final int iD;

   public NotificationType getType() {
      return this.notificationType;
   }

   public Notification(String str, NotificationType notificationType2, int n) {
      this.text = str;
      this.notificationType = notificationType2;
      this.iD = n;
   }

   public Notification(String str, NotificationType notificationType2) {
      this(str, notificationType2, notificationType2.getTypeID());
   }

   public int getID() {
      return this.iD;
   }

   public String getText() {
      return this.text;
   }
}
