package org.rusherhack.core.setting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public abstract class OptionSetting<T> extends Setting<T> {
   public final ArrayList<T> options = new ArrayList<>();

   public OptionSetting(String str, T t, T... ts) {
      this(str, "", (T)t, (T[])ts);
   }

   public OptionSetting(String str, String str2, T t, T... ts) {
      super(str, str2, (T)t);
      if (t != null) {
         this.options.add((T)t);
      }

      this.options.addAll(Arrays.asList((T[])ts));
   }

   public OptionSetting<T> onChange(Runnable task) {
      return (OptionSetting<T>)super.onChange(task);
   }

   public void sort(Comparator<T> comparator) {
      this.options.sort(comparator);
   }

   public OptionSetting<T> setVisibility(BooleanSupplier booleanSupplier) {
      return (OptionSetting<T>)super.setVisibility(booleanSupplier);
   }

   public OptionSetting<T> onChange(Consumer<T> consumer) {
      return (OptionSetting<T>)super.onChange(consumer);
   }

   public OptionSetting<T> setShouldSerialize(boolean flag) {
      return (OptionSetting<T>)super.setShouldSerialize(flag);
   }

   public OptionSetting<T> setDescription(String str) {
      return (OptionSetting<T>)super.setDescription(str);
   }

   public OptionSetting<T> addOption(T t) {
      if (this.options.contains(t)) {
         return this;
      }

      this.options.add((T)t);
      return this;
   }

   public OptionSetting<T> setHidden(boolean flag) {
      return (OptionSetting<T>)super.setHidden(flag);
   }

   public ArrayList<T> getOptions() {
      return this.options;
   }
}
