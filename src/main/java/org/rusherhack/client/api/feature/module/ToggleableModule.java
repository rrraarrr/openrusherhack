package org.rusherhack.client.api.feature.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.core.bind.IBindable;
import org.rusherhack.core.interfaces.IToggleable;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.Setting;

public abstract class ToggleableModule extends Module implements IToggleable, IBindable {
   private boolean toggled = false;

   @Override
   public void onDisable() {
   }

   @Override
   public boolean deserialize(JsonElement element) {
      boolean flag = super.deserialize(element);
      JsonObject json = element.getAsJsonObject();
      if (flag && json.has("toggled")) {
         this.setToggled(json.get("toggled").getAsBoolean());
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void setToggled(boolean flag) {
      if (this.toggled != flag) {
         this.toggled = flag;

         try {
            if (flag) {
               this.onEnable();
            } else {
               this.onDisable();
            }
         } catch (Throwable e) {
            ILogger logger = this.getLogger();
            Object[] args = new Object[]{this.getName(), null};
            args[1] = e;
            logger.error("Error while toggling module {0}", args);
         }
      }
   }

   public ToggleableModule(String str, ModuleCategory moduleCategory) {
      this(str, "", moduleCategory);
   }

   public ToggleableModule(String str, String str2, ModuleCategory moduleCategory) {
      super(str, str2, moduleCategory);
      RusherHackAPI.getBindManager().register(this);
   }

   @Override
   public JsonElement serialize() {
      JsonObject json = super.serialize().getAsJsonObject();
      json.addProperty("toggled", this.toggled);
      return json;
   }

   @Override
   public void toggle() {
      boolean flag = !this.toggled;

      this.setToggled(flag);
   }

   @Override
   public boolean isListening() {
      if (super.isListening() && this.toggled) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean isToggled() {
      return this.toggled;
   }

   @Override
   public void onKeybindEvent() {
      long l = 90257340914380L;
      this.toggle();
      if (this.shouldNotify() && RusherHackAPI.getNotificationManager().shouldNotifyModuleToggles()) {
         MutableComponent component = Component.literal(this.toggled ? "enabled" : "disabled")
            .withStyle(Style.EMPTY.withColor(RusherHackAPI.getHudManager().getModuleToggleColor(this.toggled).getRGB()));
         long l2 = 3086678410066915700L ^ l;
         MutableComponent component2 = Component.literal(String.format("%s has been ", new Object[]{this.getDisplayName()})).append(component);
         RusherHackAPI.getNotificationManager().send(NotificationType.INFO, component2, this.hashCode());
      }
   }

   @Override
   public void onEnable() {
   }

   @Override
   public String getBindReference() {
      return String.format("feature_module_toggle_%s", new Object[]{this.getName().toLowerCase()});
   }
}
