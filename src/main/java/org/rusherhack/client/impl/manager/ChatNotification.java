package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.module.client.HUD;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.render.graphic.IGraphic;
import org.rusherhack.client.api.ui.notification.RenderableNotification;
import org.rusherhack.core.notification.NotificationType;

public final class ChatNotification extends RenderableNotification {
   private double posX;
   private double posY;
   private final NotificationManager notificationManager;
   private long lastUpdateTime = System.currentTimeMillis();
   private static final int MARGIN_RIGHT = 20;
   private double velY;
   private double velX;
   private static final int NOTIFICATION_HEIGHT = 24;

   private double getWidth() {
      double d = this.getFontRenderer().getStringWidth(this.getText());
      if (this.isTrue()) {
         d += 30.0;
      }

      double d2;
      return d2 = d + 10.0;
   }

   private boolean isTrue() {
      return true;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHovered(d, d2)) {
         this.getTimer().setTime(System.currentTimeMillis() - this.getLifeSpan() + 700L);
         return true;
      } else {
         return false;
      }
   }

   public ChatNotification(Component component, NotificationType notificationType, int n, NotificationManager notificationManager2) {
      super(component, notificationType, n);
      this.notificationManager = notificationManager2;
      Window window;
      this.posX = (window = Globals.mc.getWindow()).getGuiScaledWidth() + this.getWidth();
      this.posY = window.getGuiScaledHeight();
   }

   @Override
   public IFontRenderer getFontRenderer() {
      return this.notificationManager.getFontRenderer();
   }

   @Override
   public boolean isHovered(double d, double d2) {
      if (d >= this.posX - this.getWidth() * HUD.scale2.getValue().floatValue()
         && d <= this.posX
         && d2 >= this.posY - 24.0F * HUD.scale2.getValue()
         && d2 <= this.posY) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      Matrix3x2fStack pose = context.graphics().pose();
      this.updatePosition();
      double d3 = this.posX - this.getWidth() * HUD.scale2.getValue().floatValue();
      double d4 = this.posY - 24.0F * HUD.scale2.getValue();
      pose.pushMatrix();
      pose.translate((float)d3, (float)d4);
      pose.scale(HUD.scale2.getValue(), HUD.scale2.getValue());
      renderer.drawRoundedRectangle(0.0, 0.0, this.getWidth(), 24.0, 3.0, Integer.MIN_VALUE);
      IGraphic graphic = (IGraphic)NotificationManager.ICONS.get(this.getType());
      renderer.drawGraphicRectangle(graphic, 5.0, 2.0, 20.0, 20.0);
      font.drawString(this.getComponent(), 30.0, 12.0 - font.getFontHeight() / 2.0 + 1.0, -1, false);
      pose.popMatrix();
   }

   private void updatePosition() {
      long l = 126506972169077L;
      if (System.currentTimeMillis() - this.lastUpdateTime >= 16L) {
         double d = this.posX;
         double d2 = this.posY;
         double width = this.getWidth();
         int n = this.notificationManager.getRenderableNotificationList().indexOf(this);
         long l2 = 4846798062198355331L ^ l;
         int n2 = 20;

         for (int i = 0; i < this.notificationManager.getRenderableNotificationList().size(); i++) {
            if (i <= n) {
               n2 += (int)(26.0F * HUD.scale2.getValue());
            }
         }

         Window window;
         double d3 = (window = Globals.mc.getWindow()).getGuiScaledHeight() - 24.0 * HUD.scale2.getValue().floatValue() - n2;
         double d4 = window.getGuiScaledWidth() - 20;
         double d5 = (float)(System.currentTimeMillis() - this.lastUpdateTime) / 1000.0F;
         float f;
         if ((f = (float)(this.getLifeSpan() - this.getTimer().getTime()) / 1000.0F) < 0.7) {
            d4 -= 50.0;
         }

         if (f < 0.2) {
            d4 += width * 3.0;
         }

         double d6 = d5 * 17.5;
         double d7 = d2 + this.velY * d6;
         double d8 = d + this.velX * d6;
         double d9;
         double d10 = d9 = d3 - d7;
         this.velY += d9 * d6;
         if (Math.abs(d10) < 2.0 && Math.abs(this.velY) < 0.1) {
            this.velY = 0.0;
         }

         double d11;
         double d12 = d11 = d4 - d8;
         this.velX += d11 * d6;
         if (Math.abs(d12) < 2.0 && Math.abs(this.velX) < 0.1) {
            this.velX = 0.0;
         }

         this.velX *= 0.9 - d5 * 8.0;
         this.velY *= 0.9 - d5 * 8.0;
         this.posX = d8;
         this.posY = d7;
         this.lastUpdateTime = System.currentTimeMillis();
      }
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
   }

   public ChatNotification(Component component, NotificationType notificationType, NotificationManager notificationManager2) {
      this(component, notificationType, notificationType.getTypeID(), notificationManager2);
   }
}
