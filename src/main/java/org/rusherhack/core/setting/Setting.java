package org.rusherhack.core.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.interfaces.IHideable;
import org.rusherhack.core.serialize.JsonSerializable;

public abstract class Setting<T> implements IFeature, IHideable, JsonSerializable {
   public T defaultValue;
   public boolean shouldSerialize;
   public String displayName = "";
   public Setting<?> parent;
   public boolean hidden;
   public IFeature attachedFeature;
   public BooleanSupplier visibilityTest;
   public boolean shouldHaveCommand;
   public final List<Setting<?>> subSettings;
   public Consumer<T> consumer;
   public T value;
   public String description = "";
   public final String name;

   public abstract T parseValue(String str, boolean flag);

   public Consumer<T> getConsumer() {
      return this.consumer;
   }

   public void reset(boolean flag) {
      this.setValue(this.defaultValue);
      Iterator it;
      if (flag) {
         for (it = this.subSettings.iterator(); it.hasNext(); ) {
            Setting setting = (Setting)it.next();
            setting.reset(true);
         }
      }
   }

   public Setting(String str, String str2, T t) {
      this.hidden = false;
      this.subSettings = new ArrayList<>();
      this.parent = null;
      this.attachedFeature = null;
      this.consumer = null;
      this.visibilityTest = () -> {
         return true;
      };
      this.shouldSerialize = true;
      this.shouldHaveCommand = true;
      this.displayName = str;
      this.name = str.toLowerCase().replace(" ", "_");
      this.description = str2;
      this.value = this.defaultValue = (T)t;
   }

   public Setting<T> onChange(Runnable task) {
      return this.onChange(a -> {
         task.run();
      });
   }

   public void setAttachedFeature(IFeature feature) {
      this.attachedFeature = feature;

      for (Iterator it = this.getSubSettings().iterator(); it.hasNext(); ) {
         ((Setting)it.next()).setAttachedFeature(feature);
      }
   }

   @Override
   public boolean reset() {
      this.reset(true);
      return true;
   }

   public Setting<T> setShouldHaveCommand(boolean flag) {
      this.shouldHaveCommand = flag;
      return this;
   }

   public void setValueObj(Object obj) {
      this.setValue((T)obj);
   }

   private boolean fromJson(JsonElement element) {
      if (!element.isJsonArray()) {
         return false;
      }

      boolean flag = false;
      Iterator it = element.getAsJsonArray().iterator();

      label41:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            JsonElement element2;
            if ((element2 = (JsonElement)it.next()).isJsonObject()) {
               JsonObject json;
               if ((json = element2.getAsJsonObject()).has("name")) {
                  String str = json.get("name").getAsString();
                  Iterator it3 = this.subSettings.iterator();

                  while (it3.hasNext()) {
                     Setting setting;
                     if ((setting = (Setting)it3.next()).getName().equalsIgnoreCase(str)) {
                        if (setting.deserialize(element2)) {
                           flag = true;
                        }
                        continue label41;
                     }
                  }
               }
               continue label41;
            }
         }

         return flag;
      }
   }

   public List<Setting<?>> getSubSettings() {
      return this.subSettings;
   }

   @Override
   public String getDescription() {
      return this.description;
   }

   public void setParent(Setting<?> setting) {
      this.parent = setting;
   }

   public boolean deserialize(JsonElement element) {
      if (element.isJsonObject() && !element.isJsonNull()) {
         JsonObject json;
         boolean flag = (json = element.getAsJsonObject()).has("value") && this.deserializeValue(json.get("value"));

         boolean flag2 = flag;
         if (json.has("subSettings") && this.fromJson(json.get("subSettings"))) {
            flag2 = true;
         }

         return flag2;
      } else {
         return false;
      }
   }

   private JsonElement toJson() {
      JsonArray array = new JsonArray();
      Iterator it = this.subSettings.iterator();

      while (it.hasNext()) {
         Setting setting;
         if ((setting = (Setting)it.next()).shouldSerialize(false)) {
            array.add(setting.serialize());
         }
      }

      return array;
   }

   public Setting(String str, T t) {
      this(str, "", (T)t);
   }

   public String getFullName() {
      return this.parent != null ? this.parent.getFullName() + "." + this.name : this.name;
   }

   public AbstractCommand createCommand(AbstractCommand cmd) {
      return new Setting$1(this, cmd, this);
   }

   public JsonElement serialize() {
      JsonObject json = new JsonObject();
      json.addProperty("name", this.getName());
      json.add("value", this.serializeValue());
      if (!this.subSettings.isEmpty()) {
         json.add("subSettings", this.toJson());
      }

      return json;
   }

   public void addSubSettings(Setting<?>... setting) {
      this.subSettings.addAll(Arrays.asList(setting));
      Setting[] settings = setting;
      int n = settings.length;

      for (int i = 0; i < n; ) {
         settings[i++].parent = this;
      }
   }

   public abstract boolean deserializeValue(JsonElement element);

   public Setting<T> setVisibility(BooleanSupplier booleanSupplier) {
      this.visibilityTest = booleanSupplier;
      return this;
   }

   public Setting<T> onChange(Consumer<T> consumer2) {
      this.consumer = consumer2;
      return this;
   }

   public T getDefaultValue() {
      return this.defaultValue;
   }

   public Setting<T> setDescription(String str) {
      this.description = str;
      return this;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public Setting<?> getSubSetting(String str) {
      String[] strings;
      String str2 = (strings = str.replace(":", ".").split("\\."))[0];
      Iterator it = this.subSettings.iterator();

      while (it.hasNext()) {
         Setting setting;
         if ((setting = (Setting)it.next()).getName().equalsIgnoreCase(str2)) {
            int n = strings.length;
            if (n > 1) {
               int n2 = str2.length();
               return setting.getSubSetting(str.substring(n2 + 1));
            }

            return setting;
         }
      }

      return null;
   }

   public Setting<?> getParent() {
      return this.parent;
   }

   @Deprecated
   public Setting<T> setChangeAction(Runnable task) {
      return this.onChange(task);
   }

   public List<Setting<?>> getAllSubSettings() {
      ArrayList list = new ArrayList<>(this.subSettings);
      Iterator it = this.subSettings.iterator();

      while (it.hasNext()) {
         Setting setting = (Setting)it.next();
         list.addAll(setting.getAllSubSettings());
      }

      return list;
   }

   @Override
   public String getReferenceKey() {
      StringBuilder sb = new StringBuilder();
      if (this.attachedFeature != null) {
         sb.append(this.attachedFeature.getReferenceKey()).append(".");
      }

      return sb.append("setting.").append(this.getFullName()).toString();
   }

   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   public T getValue() {
      return this.value;
   }

   @Override
   public boolean isHidden() {
      if (!this.hidden && this.visibilityTest.getAsBoolean()) {
         return false;
      }

      return true;
   }

   public boolean shouldHaveCommand() {
      return this.shouldHaveCommand;
   }

   public boolean isHiddenByDefault() {
      return this.hidden;
   }

   public Setting<T> setHidden(boolean flag) {
      this.hidden = flag;
      return this;
   }

   public void setValue(T t) {
      if (this.value != t) {
         this.value = (T)t;
         if (this.consumer != null) {
            this.consumer.accept((T)t);
         }
      }
   }

   public Setting<T> setShouldSerialize(boolean flag) {
      this.shouldSerialize = flag;
      return this;
   }

   @Override
   public boolean shouldSerialize(boolean flag) {
      return this.shouldSerialize;
   }

   public void setDisplayName(String str) {
      this.displayName = str;
   }

   public abstract String getDisplayValue();

   public abstract JsonElement serializeValue();
}
