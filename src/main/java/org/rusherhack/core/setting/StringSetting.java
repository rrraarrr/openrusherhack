package org.rusherhack.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class StringSetting extends Setting<String> {
   private final LinkedHashSet<String> options = new LinkedHashSet<>();
   private boolean nameVisible = true;

   public LinkedHashSet<String> getOptions() {
      return this.options;
   }

   @Override
   public JsonElement serializeValue() {
      return new JsonPrimitive((String)this.getValue());
   }

   public StringSetting onChange(Runnable task) {
      return (StringSetting)super.onChange(task);
   }

   public void setValue(String str) {
      boolean flag = !this.options.isEmpty();

      if (flag) {
         Iterator it = this.options.iterator();

         while (it.hasNext()) {
            String str2;
            if ((str2 = (String)it.next()).equalsIgnoreCase(str)) {
               super.setValue(str2);
               return;
            }
         }
      } else {
         super.setValue(str);
      }
   }

   public StringSetting setDescription(String str) {
      return (StringSetting)super.setDescription(str);
   }

   public StringSetting(String str, String str2) {
      super(str, "", str2);
   }

   public StringSetting setNameVisible(boolean flag) {
      this.nameVisible = flag;
      return this;
   }

   public boolean isNameVisible() {
      return this.nameVisible;
   }

   public StringSetting onChange(Consumer<String> consumer) {
      return (StringSetting)super.onChange(consumer);
   }

   @Override
   public boolean deserializeValue(JsonElement element) {
      if (!element.isJsonPrimitive()) {
         return false;
      }

      if (!element.getAsJsonPrimitive().isString()) {
         return false;
      }

      String str;
      if ((str = element.getAsString()) == null) {
         return false;
      }

      this.setValue(str);
      return true;
   }

   public String parseValue(String str, boolean flag) {
      boolean flag2 = !this.options.isEmpty();

      if (flag2) {
         Iterator it = this.options.iterator();

         while (it.hasNext()) {
            String str2;
            if ((str2 = (String)it.next()).equalsIgnoreCase(str)) {
               if (flag) {
                  super.setValue(str2);
               }

               return str2;
            }
         }

         return null;
      } else {
         if (flag) {
            super.setValue(str);
         }

         return str;
      }
   }

   public void addOptions(String... strings) {
      this.options.addAll(List.of(strings));
   }

   public StringSetting setHidden(boolean flag) {
      return (StringSetting)super.setHidden(flag);
   }

   public StringSetting setShouldSerialize(boolean flag) {
      return (StringSetting)super.setShouldSerialize(flag);
   }

   public StringSetting(String str, String str2, String str3) {
      super(str, str2, str3);
   }

   @Override
   public String getDisplayValue() {
      return (String)this.getValue();
   }

   public StringSetting(String str, String str2, String str3, String... strings) {
      super(str, str2, str3);
      this.options.addAll(List.of(strings));
   }

   public StringSetting setVisibility(BooleanSupplier booleanSupplier) {
      return (StringSetting)super.setVisibility(booleanSupplier);
   }
}
