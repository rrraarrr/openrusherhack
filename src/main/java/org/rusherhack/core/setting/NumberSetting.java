package org.rusherhack.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.text.DecimalFormat;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import org.rusherhack.core.utils.MathUtils;

public class NumberSetting<T extends Number> extends Setting<T> {
   private boolean clampMin;
   private final T maximum;
   private boolean clampMax;
   private final T minimum;
   private boolean incremental = false;
   private double incrementStep = 1.0;
   public static final DecimalFormat DISPLAY_FORMAT = new DecimalFormat("0.#####");

   public NumberSetting<T> setShouldSerialize(boolean flag) {
      return (NumberSetting<T>)super.setShouldSerialize(flag);
   }

   @Override
   public String getDisplayValue() {
      return DISPLAY_FORMAT.format(this.getValue());
   }

   public NumberSetting(String str, T t, T t2, T t3) {
      this(str, "", (T)t, (T)t2, (T)t3);
   }

   public NumberSetting<T> clampMax() {
      this.clampMax = true;
      return this;
   }

   @Override
   public boolean deserializeValue(JsonElement element) {
      if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
         Number number = element.getAsJsonPrimitive().getAsNumber();
         Number number2;
         if ((number2 = this.castValue(number.doubleValue())) == null) {
            return false;
         }

         this.setValue((T)number2);
         return true;
      } else {
         return false;
      }
   }

   public NumberSetting<T> incremental(double d) {
      this.incremental = true;
      this.incrementStep = d;
      return this;
   }

   public NumberSetting<T> clampMin() {
      this.clampMin = true;
      return this;
   }

   public void setValue(double d, boolean flag, boolean flag2) {
      boolean flag3;
      label30: {
         if (flag) {
            if (this.clampMax && d > this.maximum.doubleValue()) {
               d = this.maximum.doubleValue();
               flag3 = flag2;
               break label30;
            }

            if (this.clampMin && d < this.minimum.doubleValue()) {
               d = this.minimum.doubleValue();
            }
         }

         flag3 = flag2;
      }

      if (flag3 && this.incremental) {
         d = MathUtils.round(d, this.incrementStep);
      }

      Number number;
      if ((number = this.castValue(d)) != null) {
         this.setValue((T)number);
      }
   }

   @Override
   public void setValueObj(Object obj) {
      if (obj instanceof Number number) {
         this.setValue(number.doubleValue());
      }
   }

   @Override
   public JsonElement serializeValue() {
      return new JsonPrimitive(this.getValue());
   }

   public T getMaximum() {
      return this.maximum;
   }

   public NumberSetting<T> onChange(Consumer<T> consumer) {
      return (NumberSetting<T>)super.onChange(consumer);
   }

   public T getMinimum() {
      return this.minimum;
   }

   public NumberSetting<T> setDescription(String str) {
      return (NumberSetting<T>)super.setDescription(str);
   }

   public void setValue(double d) {
      this.setValue(d, false, false);
   }

   public NumberSetting<T> setHidden(boolean flag) {
      return (NumberSetting<T>)super.setHidden(flag);
   }

   public NumberSetting<T> setVisibility(BooleanSupplier booleanSupplier) {
      return (NumberSetting<T>)super.setVisibility(booleanSupplier);
   }

   private T castValue(double d) {
      if (this.getValue() instanceof Double) {
         return (T)Double.valueOf(d);
      } else if (this.getValue() instanceof Float) {
         return (T)Float.valueOf((float)d);
      } else if (this.getValue() instanceof Long) {
         return (T)Long.valueOf((long)d);
      } else if (this.getValue() instanceof Integer) {
         return (T)Integer.valueOf((int)d);
      } else if (this.getValue() instanceof Short) {
         return (T)Short.valueOf((short)d);
      } else {
         return (T)(this.getValue() instanceof Byte ? Byte.valueOf((byte)d) : null);
      }
   }

   public NumberSetting<T> onChange(Runnable task) {
      return (NumberSetting<T>)super.onChange(task);
   }

   public T parseValue(String str, boolean flag) {
      try {
         Number number = this.castValue(Double.parseDouble(str));
         if (flag) {
            this.setValue((T)number);
         }

         return (T)number;
      } catch (Throwable e) {
         return null;
      }
   }

   public NumberSetting(String str, String str2, T t, T t2, T t3) {
      super(str, str2, (T)t);
      this.minimum = (T)t2;
      this.maximum = (T)t3;
      this.clampMin = this.clampMax = false;
   }
}
