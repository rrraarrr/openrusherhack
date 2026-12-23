package org.rusherhack.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.utils.StringUtils;

public class EnumSetting<T extends Enum<?>> extends Setting<T> {
   @Override
   public String getDisplayValue() {
      return StringUtils.toTitleCase(this.getValue().name());
   }

   public EnumSetting<T> onChange(Consumer<T> consumer) {
      return (EnumSetting<T>)super.onChange(consumer);
   }

   public EnumSetting<T> setDescription(String str) {
      return (EnumSetting<T>)super.setDescription(str);
   }

   public EnumSetting<T> setHidden(boolean flag) {
      return (EnumSetting<T>)super.setHidden(flag);
   }

   public void decrement() {
      Enum[] enums = (Enum[])((Enum)this.getValue()).getClass().getEnumConstants();
      int n = ((Enum)this.getValue()).ordinal();
      int n2;
      if ((n2 = n - 1) < 0) {
         int n3 = enums.length;
         this.setValue((T)enums[n3 - 1]);
      } else {
         this.setValue((T)enums[n2]);
      }
   }

   public EnumSetting<T> onChange(Runnable task) {
      return (EnumSetting<T>)super.onChange(task);
   }

   public EnumSetting(String str, T t) {
      super(str, (T)t);
   }

   @Override
   public JsonElement serializeValue() {
      return new JsonPrimitive(this.getValue().name());
   }

   public EnumSetting<T> setShouldSerialize(boolean flag) {
      return (EnumSetting<T>)super.setShouldSerialize(flag);
   }

   public String[] getOptions(boolean flag) {
      Enum[] enums;
      String[] strings = new String[(enums = (Enum[])((Enum)this.getValue()).getClass().getEnumConstants()).length];

      for (int i = 0; i < enums.length; i++) {
         strings[i] = flag ? StringUtils.toTitleCase(enums[i].name()) : enums[i].name();
      }

      return strings;
   }

   public EnumSetting(String str, String str2, T t) {
      super(str, str2, (T)t);
   }

   public EnumSetting<T> setVisibility(BooleanSupplier booleanSupplier) {
      return (EnumSetting<T>)super.setVisibility(booleanSupplier);
   }

   @Override
   public AbstractCommand createCommand(AbstractCommand cmd) {
      return new EnumSetting$1(this, cmd, this);
   }

   public void increment() {
      Enum[] enums = (Enum[])((Enum)this.getValue()).getClass().getEnumConstants();
      int n = ((Enum)this.getValue()).ordinal();
      int n2;
      n = n2 = n + 1;
      int n3 = enums.length;
      if (n > n3 - 1) {
         this.setValue((T)enums[0]);
      } else {
         this.setValue((T)enums[n2]);
      }
   }

   public T parseValue(String str, boolean flag) {
      Enum[] enums;
      int n = (enums = (Enum[])((Enum)this.getValue()).getClass().getEnumConstants()).length;

      for (int i = 0; i < n; i++) {
         String str2;
         Enum enumVal;
         if ((str2 = (enumVal = enums[i]).name()).equalsIgnoreCase(str) || StringUtils.toTitleCase(str2).equalsIgnoreCase(str)) {
            Enum enumVal2 = enumVal;
            if (flag) {
               this.setValue((T)enumVal2);
            }

            return (T)enumVal2;
         }
      }

      return null;
   }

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
}
