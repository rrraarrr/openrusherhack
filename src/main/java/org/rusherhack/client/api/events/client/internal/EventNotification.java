package org.rusherhack.client.api.events.client.internal;

import net.minecraft.network.chat.Component;
import org.rusherhack.core.event.type.EventCancellable;
import org.rusherhack.core.notification.NotificationType;

public final class EventNotification extends EventCancellable {
   private final boolean hud;
   private final NotificationType notificationType;
   private final Component component;
   private final boolean chat;

   public EventNotification(NotificationType notificationType2, Component component2, boolean flag, boolean flag2) {
      this.notificationType = notificationType2;
      this.component = component2;
      this.chat = flag;
      this.hud = flag2;
   }

   public NotificationType getType() {
      return this.notificationType;
   }

   public Component getText() {
      return this.component;
   }

   public boolean isChat() {
      return this.chat;
   }

   public boolean isHud() {
      return this.hud;
   }
}
