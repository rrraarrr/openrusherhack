package org.rusherhack.client.impl.module.chat;
import org.rusherhack.client.impl.manager.ServerState;
import java.awt.Color;
import java.text.DecimalFormat;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class LagDetector extends ToggleableModule {
   private final BooleanSetting render = new BooleanSetting("Render", "Draws text on your screen when the server is lagging", true);
   private boolean lagging;
   private final ColorSetting color = new ColorSetting("Color", Color.WHITE);
   private final BooleanSetting notification = new BooleanSetting("Notification", false);
   private final NumberSetting<Float> delay = new NumberSetting<>("Delay", 1.5F, 0.0F, 5.0F);
   private final DecimalFormat decimalFormat;
   private final BooleanSetting clientside = new BooleanSetting("Clientside", true);

   @Override
   public boolean isListening() {
      if (super.isListening() && !Globals.mc.isLocalServer()) {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe
   private void onRender2D(EventRender2D event) {
      long l;
      if ((float)(l = System.currentTimeMillis() - ServerState.serverState.getLastUpdate()) < this.delay.getValue() * 1000.0F) {
         if ((Boolean)this.notification.getValue() && this.lagging) {
            this.sendLagAlert(false, "Server is no longer lagging");
         }

         this.lagging = false;
      } else {
         if ((Boolean)this.notification.getValue() && !this.lagging) {
            this.sendLagAlert(true, "Server has started lagging");
         }

         this.lagging = true;
         if ((Boolean)this.render.getValue()) {
            IFontRenderer font = RusherHackAPI.fonts().getHudFontRenderer();
            String str = "Server has been lagging for " + this.decimalFormat.format(l / 1000.0) + " seconds";
            double d = Math.min((float)l - this.delay.getValue() * 1000.0F, 500.0F) / 500.0 * 10.0;
            font.begin(event.getGraphics());
            font.drawString(str, (float)(event.getGraphics().guiWidth() / 2.0F - font.getStringWidth(str) / 2.0), d, this.color.getValueRGB());
            font.end();
         }
      }
   }

   private void sendLagAlert(boolean flag, String str) {
      if ((Boolean)this.clientside.getValue()) {
         NotificationType notificationType;
         String str2;
         if (flag) {
            notificationType = NotificationType.WARNING;
            str2 = str;
         } else {
            notificationType = NotificationType.INFO;
            str2 = str;
         }

         this.sendNotification(notificationType, str2, this.notification.hashCode());
      } else {
         Globals.mc.player.connection.sendChat(str);
      }
   }

   public LagDetector() {
      super("LagDetector", "Prints a message in chat/on screen when the server is lagging", ModuleCategory.CHAT);
      this.decimalFormat = new DecimalFormat("#.#");
      this.lagging = false;
      this.render.addSubSettings(new Setting[]{this.color});
      this.registerSettings(this.delay, this.render, this.notification, this.clientside);
   }
}
