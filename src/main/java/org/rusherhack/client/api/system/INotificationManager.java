package org.rusherhack.client.api.system;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.core.logging.ILog;
import org.rusherhack.core.notification.NotificationType;

public interface INotificationManager extends ILog {
   default void send(NotificationType notificationType, String str, String str2) {
      this.send(notificationType, str, str2, notificationType.getTypeID());
   }

   default void send(NotificationType notificationType, Component component, int n) {
      this.send(notificationType, "", component, n);
   }

   @Override
   default void debug(String str) {
      this.send(NotificationType.DEBUG, str);
   }

   default void chat(String str, Style style) {
      this.chat(Component.literal(str).withStyle(style));
   }

   default void chat(String str) {
      this.chat(str, Style.EMPTY);
   }

   default void chat(Component component) {
      int n = RusherHackAPI.colors().primaryColor().getRealValue().getRGB();
      this.chat(component, n, Style.EMPTY.withColor(n), 0);
   }

   default void send(NotificationType notificationType, String str) {
      this.send(notificationType, "", str);
   }

   @Override
   default void error(String str) {
      this.send(NotificationType.ERROR, str);
   }

   @Override
   default void info(String str) {
      this.send(NotificationType.INFO, str);
   }

   default void send(NotificationType notificationType, Component component) {
      this.send(notificationType, "", component);
   }

   boolean shouldNotifyModuleToggles();

   default void send(NotificationType notificationType, String str, int n) {
      this.send(notificationType, "", str, n);
   }

   @Override
   default void warn(String str) {
      this.send(NotificationType.WARNING, str);
   }

   void send(NotificationType notificationType, String str, Component component, int n);

   void chat(Component component, int n, Style style, int n2);

   default void send(NotificationType notificationType, String str, Component component) {
      this.send(notificationType, str, component, notificationType.getTypeID());
   }

   default void send(NotificationType notificationType, String str, String str2, int n) {
      this.send(notificationType, str, Component.literal(str2), n);
   }
}
