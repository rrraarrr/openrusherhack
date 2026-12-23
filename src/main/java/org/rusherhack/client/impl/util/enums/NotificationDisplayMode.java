package org.rusherhack.client.impl.util.enums;
import org.rusherhack.client.impl.module.client.HUD;

public enum NotificationDisplayMode {
   HUD,
   CHAT,
   BOTH;

   private static final NotificationDisplayMode[] $VALUES = $values();

   static {
   }

   private static NotificationDisplayMode[] $values() {
      NotificationDisplayMode[] notificationDisplayModes = new NotificationDisplayMode[]{HUD, null, null};
      notificationDisplayModes[1] = CHAT;
      notificationDisplayModes[2] = BOTH;
      return notificationDisplayModes;
   }
}
