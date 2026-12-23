package org.rusherhack.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import org.rusherhack.core.command.AbstractCommand;

public class BooleanSetting extends Setting<Boolean> {
   public static final String[] FALSE_ALIASES;
   public static final String[] TRUE_ALIASES;

   static {
      long[] longs = new long[]{-8569762169992773626L, -1967939837340155898L};
      String[] strings = new String[(int)longs[1]];
      strings[0] = "true";
      strings[1] = "on";
      strings[2] = "enable";
      strings[3] = "enabled";
      strings[4] = "1";
      strings[5] = "yes";
      TRUE_ALIASES = strings;
      strings = new String[(int)longs[0]];
      strings[0] = "false";
      strings[1] = "off";
      strings[2] = "disable";
      strings[3] = "disabled";
      strings[4] = "0";
      strings[5] = "no";
      FALSE_ALIASES = strings;
   }

   @Override
   public boolean deserializeValue(JsonElement element) {
      if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean()) {
         this.setValue(element.getAsBoolean());
         return true;
      } else {
         return false;
      }
   }

   public BooleanSetting setHidden(boolean flag) {
      return (BooleanSetting)super.setHidden(flag);
   }

   @Override
   public JsonElement serializeValue() {
      return new JsonPrimitive((Boolean)this.getValue());
   }

   public BooleanSetting onChange(Runnable task) {
      return (BooleanSetting)super.onChange(task);
   }

   @Override
   public AbstractCommand createCommand(AbstractCommand cmd) {
      return new BooleanSetting$1(this, cmd, this);
   }

   public BooleanSetting setVisibility(BooleanSupplier booleanSupplier) {
      return (BooleanSetting)super.setVisibility(booleanSupplier);
   }

   public BooleanSetting setDescription(String str) {
      return (BooleanSetting)super.setDescription(str);
   }

   public BooleanSetting setShouldSerialize(boolean flag) {
      return (BooleanSetting)super.setShouldSerialize(flag);
   }

   @Override
   public String getDisplayValue() {
      return ((Boolean)this.getValue()).toString();
   }

   public BooleanSetting onChange(Consumer<Boolean> consumer) {
      return (BooleanSetting)super.onChange(consumer);
   }

   public BooleanSetting(String str, String str2, Boolean flag) {
      super(str, str2, flag);
   }

   public BooleanSetting(String str, Boolean flag) {
      super(str, flag);
   }

   public Boolean parseValue(String str, boolean flag) {
      String[] strings = TRUE_ALIASES;
      int n = TRUE_ALIASES.length;

      for (int i = 0; i < n; i++) {
         String str2 = strings[i];
         String str3 = strings[i];
         if (str2.equalsIgnoreCase(str)) {
            if (flag) {
               this.setValue(true);
            }

            return true;
         }
      }

      String[] strings2 = FALSE_ALIASES;
      int n2 = FALSE_ALIASES.length;

      for (int j = 0; j < n2; j++) {
         String str4 = strings2[j];
         String str5 = strings2[j];
         if (str4.equalsIgnoreCase(str)) {
            if (flag) {
               this.setValue(false);
            }

            return false;
         }
      }

      return null;
   }
}
