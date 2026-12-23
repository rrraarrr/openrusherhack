package org.rusherhack.client.api.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Iterator;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.setting.OptionSetting;

public final class ModeSetting<T extends INamed> extends OptionSetting<T> {
   @Override
   public boolean deserializeValue(JsonElement element) {
      if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
         String str = element.getAsString();
         if (this.parseValue(str, true) != null) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public String getDisplayValue() {
      INamed named;
      return (named = (INamed)this.getValue()) == null ? "null" : named.getDisplayName();
   }

   public ModeSetting<T> setVisibility(BooleanSupplier booleanSupplier) {
      return (ModeSetting<T>)super.setVisibility(booleanSupplier);
   }

   public ModeSetting<T> setHidden(boolean flag) {
      return (ModeSetting<T>)super.setHidden(flag);
   }

   public ModeSetting(String str, T t, T... ts) {
      super(str, (T)t, (T[])ts);
   }

   public T parseValue(String str, boolean flag) {
      Iterator it = this.options.iterator();

      label34:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            INamed named;
            if ((named = (INamed)it.next()) != null) {
               String[] strings;
               int n = (strings = named.getAliases()).length;

               for (int i = 0; i < n; i++) {
                  String str2 = strings[i];
                  if (str.equalsIgnoreCase(str2)) {
                     if (flag) {
                        this.setValue((T)named);
                     }

                     return (T)named;
                  }
               }
               continue label34;
            }
         }

         return null;
      }
   }

   public ModeSetting<T> setDescription(String str) {
      return (ModeSetting<T>)super.setDescription(str);
   }

   public ModeSetting(String str, String str2, T t, T... ts) {
      super(str, str2, (T)t, (T[])ts);
   }

   @Override
   public JsonElement serializeValue() {
      INamed named = (INamed)this.getValue();
      return new JsonPrimitive(named == null ? "null" : named.getName());
   }

   public ModeSetting<T> setShouldSerialize(boolean flag) {
      return (ModeSetting<T>)super.setShouldSerialize(flag);
   }

   public ModeSetting<T> onChange(Runnable task) {
      return (ModeSetting<T>)super.onChange(task);
   }

   public ModeSetting<T> onChange(Consumer<T> consumer) {
      return (ModeSetting<T>)super.onChange(consumer);
   }
}
