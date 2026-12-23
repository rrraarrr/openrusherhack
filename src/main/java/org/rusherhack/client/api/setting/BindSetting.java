package org.rusherhack.client.api.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.setting.Setting;

public class BindSetting extends Setting<IKey> {
   public BindSetting onChange(Consumer<IKey> consumer) {
      return (BindSetting)super.onChange(consumer);
   }

   public BindSetting onChange(Runnable task) {
      return (BindSetting)super.onChange(task);
   }

   public BindSetting setShouldSerialize(boolean flag) {
      return (BindSetting)super.setShouldSerialize(flag);
   }

   public BindSetting(String str, String str2, IKey key) {
      super(str, str2, key);
   }

   public BindSetting setHidden(boolean flag) {
      return (BindSetting)super.setHidden(flag);
   }

   public BindSetting setDescription(String str) {
      return (BindSetting)super.setDescription(str);
   }

   public BindSetting(String str, IKey key) {
      super(str, key);
   }

   @Override
   public JsonElement serializeValue() {
      IKey key = (IKey)this.getValue();
      return new JsonPrimitive(key.getLabel(true));
   }

   public BindSetting setVisibility(BooleanSupplier booleanSupplier) {
      return (BindSetting)super.setVisibility(booleanSupplier);
   }

   @Override
   public boolean deserializeValue(JsonElement element) {
      if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
         this.setValue(RusherHackAPI.getBindManager().parseKey(element.getAsJsonPrimitive().getAsString()));
         return true;
      } else {
         return false;
      }
   }

   public IKey parseValue(String str, boolean flag) {
      IKey key = RusherHackAPI.getBindManager().parseKey(str);
      if (flag) {
         this.setValue(key);
      }

      return key;
   }

   @Override
   public String getDisplayValue() {
      return ((IKey)this.getValue()).getDisplayLabel();
   }
}
