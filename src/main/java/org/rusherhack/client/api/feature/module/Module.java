package org.rusherhack.client.api.feature.module;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.event.listener.EventListener;
import org.rusherhack.core.logging.ILoggable;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.Setting;

public abstract class Module implements IModule, EventListener, ILoggable, Globals {
   private final String name;
   private final List<String> stringList;
   private boolean notify;
   private boolean listening;
   private final List<Setting<?>> settings;
   public final ILogger logger;
   private boolean hidden;
   private final ModuleCategory category;
   private String displayName;
   private String description;
   private boolean drawn;

   @Override
   public boolean isListening() {
      return this.listening;
   }

   public void setListening(boolean flag) {
      this.listening = flag;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public AbstractCommand createCommand() {
      return new ModuleCommand(this);
   }

   @Override
   public boolean isDrawn() {
      if (!this.isHidden() && this.drawn) {
         return true;
      } else {
         return false;
      }
   }

   public Module(String str, String str2, ModuleCategory moduleCategory) {
      super();

      this.stringList = new ArrayList<>();
      this.hidden = false;
      this.drawn = true;
      this.notify = true;
      this.listening = true;
      this.settings = new ArrayList<>();
      this.name = this.displayName = str;
      this.description = str2;
      this.category = moduleCategory;
      this.logger = RusherHackAPI.createLogger(this.name);
      this.addAliases(new String[]{this.name});
   }

   @Override
   public String getReferenceKey() {
      return "feature.module." + IModule.super.getReferenceKey();
   }

   public Module(String str, ModuleCategory moduleCategory) {
      this(str, "", moduleCategory);
   }

   @Override
   public void setDrawn(boolean flag) {
      this.drawn = flag;
   }

   @Override
   public ModuleCategory getCategory() {
      return this.category;
   }

   public void sendNotification(NotificationType notificationType, Component component, int n) {
      if (this.shouldNotify()) {
         RusherHackAPI.getNotificationManager().send(notificationType, this.getName(), component, n);
      }
   }

   public void sendNotification(NotificationType notificationType, Component component) {
      if (this.shouldNotify()) {
         RusherHackAPI.getNotificationManager().send(notificationType, this.getName(), component);
      }
   }

   @Override
   public void sendNotification(NotificationType notificationType, String str, int n) {
      if (this.shouldNotify()) {
         RusherHackAPI.getNotificationManager().send(notificationType, this.getName(), str, n);
      }
   }

   public void addAliases(String... strings) {
      this.stringList.addAll(Arrays.asList(strings));
   }

   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   public JsonElement serialize() {
      JsonObject json = new JsonObject();
      json.addProperty("name", this.name);
      json.addProperty("drawn", this.drawn);
      json.addProperty("notifications", this.notify);
      if (!this.settings.isEmpty()) {
         JsonArray array = new JsonArray();
         Iterator it = this.settings.iterator();

         while (it.hasNext()) {
            Setting setting;
            if ((setting = (Setting)it.next()).shouldSerialize(false)) {
               array.add(setting.serialize());
            }
         }

         json.add("settings", array);
      }

      return json;
   }

   public boolean deserialize(JsonElement element) {
      if (element.isJsonObject() && !element.isJsonNull()) {
         JsonObject json;
         if (!(json = element.getAsJsonObject()).has("name")) {
            return false;
         }

         JsonObject json2;
         if (json.has("hidden")) {
            boolean flag = !json.get("hidden").getAsBoolean();

            this.drawn = flag;
            json2 = json;
         } else {
            if (json.has("drawn")) {
               this.drawn = json.get("drawn").getAsBoolean();
            }

            json2 = json;
         }

         if (json2.has("notifications")) {
            this.notify = json.get("notifications").getAsBoolean();
         }

         if (json.has("settings")) {
            Iterator it = json.get("settings").getAsJsonArray().iterator();

            label45:
            while (true) {
               Iterator it2 = it;

               while (true) {
                  if (!it2.hasNext()) {
                     break label45;
                  }

                  JsonElement element2;
                  if ((element2 = (JsonElement)it.next()).isJsonObject()) {
                     String str = element2.getAsJsonObject().get("name").getAsString();
                     Setting setting;
                     if ((setting = this.getSetting(str)) != null) {
                        setting.deserialize(element2);
                     }
                     break;
                  }

                  it2 = it;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Deprecated(forRemoval = true)
   public void setNotifications(boolean flag) {
      this.setNotify(flag);
   }

   @Override
   public void sendNotification(NotificationType notificationType, String str) {
      if (this.shouldNotify()) {
         RusherHackAPI.getNotificationManager().send(notificationType, this.getName(), str);
      }
   }

   @Override
   public ILogger getLogger() {
      return this.logger;
   }

   @Override
   public String getDescription() {
      return this.description;
   }

   @Override
   public boolean isHidden() {
      return this.hidden;
   }

   @Override
   public List<Setting<?>> getSettings() {
      return this.settings;
   }

   public boolean shouldNotify() {
      return this.notify;
   }

   public void setDescription(String str) {
      this.description = str;
   }

   @Override
   public void registerSettings(Setting<?>... setting) {
      IModule.super.registerSettings(setting);
   }

   public void setHidden(boolean flag) {
      this.hidden = flag;
   }

   @Deprecated(forRemoval = true)
   public boolean areNotificationsEnabled() {
      return this.shouldNotify();
   }

   public void setNotify(boolean flag) {
      this.notify = flag;
   }

   @Override
   public String[] getAliases() {
      return this.stringList.toArray(new String[0]);
   }

   public void setDisplayName(String str) {
      this.displayName = str;
      this.addAliases(new String[]{str});
   }
}
