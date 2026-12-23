package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.util.enums.ChatFilterMode;
import org.rusherhack.client.impl.util.enums.NotificationDisplayMode;
import org.rusherhack.client.impl.util.switchmap.NotificationManagerSwitchMap;
import org.rusherhack.client.impl.module.client.HUD;

import com.google.common.collect.ImmutableMap;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.gui.IMixinChatComponent;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.input.EventMouse$Key;
import org.rusherhack.client.api.events.client.internal.EventNotification;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.render.IRenderable2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.graphic.IGraphic;
import org.rusherhack.client.api.render.graphic.VectorGraphic;
import org.rusherhack.client.api.system.INotificationManager;
import org.rusherhack.client.api.ui.notification.RenderableNotification;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.interfaces.ITickable;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.notification.type.LivingNotification;
import org.rusherhack.core.notification.type.Notification;

public final class NotificationManager implements INotificationManager, IRenderable2D, Globals {
   private final List<LivingNotification> livingNotificationList = new CopyOnWriteArrayList<>();
   public static ImmutableMap<NotificationType, IGraphic> ICONS;
   private final List<RenderableNotification> renderableNotificationList = new CopyOnWriteArrayList<>();
   private final Queue<Runnable> runnableQueue = new ConcurrentLinkedQueue<>();
   private static final byte[] bytes;

   public void addRenderableNotification(RenderableNotification renderableNotification) {
      this.renderableNotificationList.add(renderableNotification);
   }

   public void queueChatNotification(Component component, int n, Style style, int n2, boolean flag) {
      if (flag) {
         RusherHackClient.logger.info(component.getString());
      }

      if (Globals.mc.level != null) {
         this.runnableQueue.add(() -> {
            sendChatNotification(component, n, style, n2);
         });
      }
   }

   public NotificationManager() {
      try {
         ICONS = ImmutableMap.<NotificationType, IGraphic>builder()
            .put(NotificationType.INFO, new VectorGraphic("rusherhack/graphics/notices/info.svg", 112, 126))
            .put(NotificationType.WARNING, new VectorGraphic("rusherhack/graphics/notices/warning.svg", 128, 128))
            .put(NotificationType.ERROR, new VectorGraphic("rusherhack/graphics/notices/error.svg", 128, 128))
            .put(NotificationType.HINT, new VectorGraphic("rusherhack/graphics/notices/hint.svg", 128, 128))
            .put(NotificationType.DEBUG, new VectorGraphic("rusherhack/graphics/notices/warning.svg", 128, 128))
            .build();
      } catch (Throwable e) {
         RusherHackClient.logger.error("Failed to load notification icons.", new Object[]{e});
      }

      if (RusherHackClient.IS_DEV_ENV) {
         RusherHackClient.rusherHackClient
            .getBindManager()
            .register(
               () -> this.addRenderableNotification(
                  new ChatNotification(
                     Component.literal("This is a test notification."), NotificationType.values()[new Random().nextInt(NotificationType.values().length)], this
                  )
               ),
               new KeyboardKey(296)
            );
      }

      RusherHackClient.eventBus.subscribe(this);
   }

   private static void sendChatNotification(Component component, int n, Style style, int n2) {
      if (Globals.mc.level != null) {
         GuiMessageTag guiMessageTag = new GuiMessageTag(n, null, Component.literal("RusherHack"), "RusherHack");
         MutableComponent component2 = Component.literal("[").append(Component.literal("rusherhack").withStyle(style)).append(Component.literal("] "));
         short s = 256;
         byte[] bytes2;
         ByteBuffer.wrap(bytes2 = Arrays.copyOf(bytes, s)).putInt(bytes.length, n2);
         MessageSignature messageSignature = new MessageSignature(bytes2);
         Globals.mc.gui.getChat().addMessage(component2.append(component), messageSignature, guiMessageTag);
      }
   }

   static {
      byte[] bytes2 = new byte[]{13, 0, 0, 0, 0, 0, 0, 0};
      bytes2[1] = 14;
      bytes2[2] = 10;
      bytes2[3] = 13;
      bytes2[4] = 11;
      bytes2[5] = 14;
      bytes2[6] = 14;
      bytes2[7] = 15;
      bytes = bytes2;
   }

   @Subscribe
   private void onMouseKey(EventMouse$Key key) {
      int action = key.getAction();
      Iterator it;
      if (action == 1 && key.getButton() == 0) {
         for (it = this.renderableNotificationList.iterator(); it.hasNext(); ) {
            ((RenderableNotification)it.next()).mouseClicked(key.getMouseX(), key.getMouseY(), key.getButton());
         }
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onRender2D(EventRender2D event) {
      for (Runnable task = this.runnableQueue.poll(); task != null; task = this.runnableQueue.poll()) {
         task.run();
      }
   }

   @Override
   public void chat(Component component, int n, Style style, int n2) {
      this.queueChatNotification(component, n, style, n2, true);
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      if (!this.renderableNotificationList.isEmpty()) {
         this.getRenderer().begin(context.graphics(), this.getFontRenderer());

         for (Iterator it = this.renderableNotificationList.iterator(); it.hasNext(); ) {
            ((RenderableNotification)it.next()).render(context);
         }

         this.getRenderer().end();
      }
   }

   public void addNotification(Notification notification) {
      if (notification instanceof LivingNotification) {
         this.livingNotificationList.add((LivingNotification)notification);
         if (notification instanceof RenderableNotification renderableNotification) {
            this.addRenderableNotification(renderableNotification);
         }
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      this.renderableNotificationList.removeIf(LivingNotification::shouldKillSelf);
      this.livingNotificationList.removeIf(LivingNotification::shouldKillSelf);
      this.livingNotificationList.forEach(ITickable::tick);
   }

   @Override
   public void send(NotificationType notificationType, String str, Component component, int n) {
      String str2 = ChatUtils.stripFormatting(component.getString());
      String str3 = "";
      if (!str.isEmpty()) {
         str3 = String.format("[%s] ", new Object[]{str});
      } else if (notificationType != null) {
         str3 = String.format("[%s] ", new Object[]{notificationType.name()});
      }

      Style style = Style.EMPTY;
      if (notificationType != null) {
         switch (NotificationManagerSwitchMap.ints[notificationType.ordinal()]) {
            case 1:
            case 2:
               RusherHackClient.logger.info(str3 + str2);
               break;
            case 3:
               RusherHackClient.logger.warn(str3 + str2);
               style = Style.EMPTY.withColor(ChatFormatting.YELLOW);
               break;
            case 4:
               RusherHackClient.logger.error(str3 + str2);
               style = Style.EMPTY.withColor(ChatFormatting.RED);
               break;
            case 5:
               RusherHackClient.logger.debug(str3 + str2);
         }
      } else {
         RusherHackClient.logger.info(str3 + str2);
      }

      boolean flag = !HUD.mode.getValue().equals(NotificationDisplayMode.HUD);

      boolean flag2 = flag;
      if (!HUD.mode.getValue().equals(NotificationDisplayMode.CHAT)) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag3 = flag;
      EventNotification event = new EventNotification(notificationType, component, flag2, flag3);
      RusherHackClient.eventBus.post(event);
      if (!event.isCancelled()) {
         this.filterNotificationsById(n);
         if (flag2) {
            MutableComponent component2 = HUD.typePrefix.getValue() ? Component.literal(str3).append(component) : component.copy();
            if ((Boolean)HUD.typeColors.getValue()) {
               component2.withStyle(style);
            }

            int n2 = RusherHackAPI.colors().primaryColor().getRealValue().getRGB();
            this.queueChatNotification(component2, n2, Style.EMPTY.withColor(n2), n, false);
         }

         if (flag3) {
            this.runnableQueue.add(() -> {
               this.addNotification(new ChatNotification(component, notificationType == null ? NotificationType.INFO : notificationType, n, this));
            });
         }
      }
   }

   private void filterNotificationsById(int n) {
      ChatFilterMode chatFilterMode = HUD.filter.getValue();
      if (n != 0 && !chatFilterMode.equals(ChatFilterMode.OFF)) {
         for (LivingNotification livingNotification : this.livingNotificationList) {
            if (chatFilterMode.equals(ChatFilterMode.ALL) || livingNotification.getID() == n) {
               livingNotification.kill();
            }
         }

         IMixinChatComponent chatComponent = (IMixinChatComponent)Globals.mc.gui.getChat();
         HashSet set = new HashSet();
         Iterator it = chatComponent.getAllMessages().iterator();

         label47:
         while (true) {
            Iterator it2 = it;

            while (it2.hasNext()) {
               GuiMessage guiMessage;
               MessageSignature messageSignature;
               if ((messageSignature = (guiMessage = (GuiMessage)it.next()).signature()) == null) {
                  it2 = it;
               } else {
                  byte[] bytes2;
                  byte[] bytes3 = bytes2 = messageSignature.bytes();
                  int n2 = bytes.length;
                  byte b = 0;
                  byte[] bytes4 = Arrays.copyOfRange(bytes3, b, n2);
                  byte[] bytes5 = bytes;
                  if (Arrays.equals(bytes4, bytes5)) {
                     int n3 = ByteBuffer.wrap(bytes2).getInt(bytes.length);
                     if (chatFilterMode.equals(ChatFilterMode.ALL) || n3 == n) {
                        set.add(guiMessage);
                     }
                     continue label47;
                  }

                  it2 = it;
               }
            }

            if (!set.isEmpty()) {
               try {
                  chatComponent.getAllMessages().removeAll(set);
                  RusherHackAPI.schedule(chatComponent::invokeRefreshTrimmedMessage);
                  return;
               } catch (Throwable e) {
                  RusherHackClient.logger.warn("Failed to filter chat notification!", new Object[]{e});
               }
            }

            return;
         }
      }
   }

   @Override
   public boolean shouldNotifyModuleToggles() {
      return (Boolean)HUD.moduleToggle.getValue();
   }

   public List<RenderableNotification> getRenderableNotificationList() {
      return this.renderableNotificationList;
   }
}
