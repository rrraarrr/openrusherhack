package org.rusherhack.core.setting;

import com.google.gson.JsonElement;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import org.rusherhack.core.command.AbstractCommand;

public class NullSetting extends Setting<Object> {
   public NullSetting(String str) {
      super(str, null);
   }

   public NullSetting setVisibility(BooleanSupplier booleanSupplier) {
      return (NullSetting)super.setVisibility(booleanSupplier);
   }

   public NullSetting onChange(Consumer<Object> consumer) {
      return (NullSetting)super.onChange(consumer);
   }

   @Override
   public String getDisplayValue() {
      return "null";
   }

   @Override
   public AbstractCommand createCommand(AbstractCommand cmd) {
      return null;
   }

   @Override
   public boolean deserializeValue(JsonElement element) {
      return false;
   }

   public NullSetting onChange(Runnable task) {
      return (NullSetting)super.onChange(task);
   }

   public NullSetting setHidden(boolean flag) {
      return (NullSetting)super.setHidden(flag);
   }

   @Override
   public JsonElement serializeValue() {
      return null;
   }

   public NullSetting setShouldSerialize(boolean flag) {
      return (NullSetting)super.setShouldSerialize(flag);
   }

   @Override
   public Object parseValue(String str, boolean flag) {
      return null;
   }

   @Override
   public void setValue(Object obj) {
   }

   public NullSetting setDescription(String str) {
      return (NullSetting)super.setDescription(str);
   }

   public NullSetting(String str, String str2) {
      super(str, str2, null);
   }
}
