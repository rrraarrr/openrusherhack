package org.rusherhack.core.notification;

public enum NotificationType {
   INFO(1, 5000L),
   WARNING(2, 7500L),
   ERROR(3, 10000L),
   HINT(4, 5000L),
   DEBUG(256, 5000L);

   private static final NotificationType[] $VALUES = $values();
   private final int typeID;
   private final long lifeSpan;

   public long getLifeSpan() {
      return this.lifeSpan;
   }

   private static NotificationType[] $values() {
      NotificationType[] notificationTypes = new NotificationType[]{INFO, null, null, null, null};
      notificationTypes[1] = WARNING;
      notificationTypes[2] = ERROR;
      notificationTypes[3] = HINT;
      notificationTypes[4] = DEBUG;
      return notificationTypes;
   }

   NotificationType(int n, long l) {
      this.typeID = n;
      this.lifeSpan = l;
   }

   public static NotificationType fromTypeID(int n) {
      NotificationType[] notificationTypes;
      int n2 = (notificationTypes = values()).length;

      for (int i = 0; i < n2; i++) {
         NotificationType notificationType;
         if ((notificationType = notificationTypes[i]).getTypeID() == n) {
            return notificationType;
         }
      }

      return null;
   }

   public int getTypeID() {
      return this.typeID;
   }
}
