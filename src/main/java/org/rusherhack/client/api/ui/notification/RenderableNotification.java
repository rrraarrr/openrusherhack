package org.rusherhack.client.api.ui.notification;

import net.minecraft.network.chat.Component;
import org.rusherhack.client.api.render.IRenderable2D;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.interfaces.IClickable;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.notification.type.LivingNotification;

public abstract class RenderableNotification extends LivingNotification implements IRenderable2D, IClickable {
   private final Component component;

   public RenderableNotification(String str, NotificationType notificationType, int n) {
      this(Component.literal(str), notificationType, n);
   }

   public Component getComponent() {
      return this.component;
   }

   public RenderableNotification(Component component2, NotificationType notificationType, int n) {
      super(ChatUtils.stripFormatting(component2.getString()), notificationType, n);

      this.component = component2;
   }

   public RenderableNotification(String str, NotificationType notificationType) {
      this(Component.literal(str), notificationType);
   }

   public RenderableNotification(Component component2, NotificationType notificationType) {
      super(ChatUtils.stripFormatting(component2.getString()), notificationType);

      this.component = component2;
   }
}
