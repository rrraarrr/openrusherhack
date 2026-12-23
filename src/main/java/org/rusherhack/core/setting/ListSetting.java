package org.rusherhack.core.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import org.rusherhack.core.command.AbstractCommand;

public abstract class ListSetting<T> extends Setting<ListSetting$ListHolder<T>> implements Iterable<T> {
   private final boolean toggleable;

   public AbstractCommand createClearCommand(AbstractCommand cmd) {
      return new ListSetting$6(this, cmd, "clear", "Clears the list");
   }

   public Collection<T> getList() {
      return ((ListSetting$ListHolder)this.getValue()).items();
   }

   public ListSetting<T> setDescription(String str) {
      return (ListSetting<T>)super.setDescription(str);
   }

   public ListSetting(String str, T... ts) {
      this(str, "", new ArrayList<>(List.of((T[])ts)));
   }

   @Override
   public AbstractCommand createCommand(AbstractCommand cmd) {
      Setting$SettingCommand settingCommand;
      ListSetting listSetting;
      if (this.toggleable) {
         settingCommand = new ListSetting$1(this, cmd, this);
         listSetting = this;
      } else {
         settingCommand = new ListSetting$2(this, cmd, this);
         listSetting = this;
      }

      AbstractCommand cmd2;
      if ((cmd2 = listSetting.createAddCommand(settingCommand)) != null) {
         settingCommand.registerSubCommand(cmd2);
      }

      AbstractCommand cmd3;
      if ((cmd3 = this.createRemoveCommand(settingCommand)) != null) {
         settingCommand.registerSubCommand(cmd3);
      }

      AbstractCommand cmd4;
      if ((cmd4 = this.createListCommand(settingCommand)) != null) {
         settingCommand.registerSubCommand(cmd4);
      }

      AbstractCommand cmd5;
      if ((cmd5 = this.createClearCommand(settingCommand)) != null) {
         settingCommand.registerSubCommand(cmd5);
      }

      return settingCommand;
   }

   public boolean add(T t) {
      boolean flag;
      if ((flag = this.getList().add((T)t)) && super.consumer != null) {
         super.consumer.accept(this.getValue());
      }

      return flag;
   }

   public AbstractCommand createRemoveCommand(AbstractCommand cmd) {
      ListSetting$4 v4;
      ListSetting$4 v42 = v4 = new ListSetting$4(this, cmd, "remove", "Removes from the list");
      String[] strings = new String[]{"rm", null, null};
      strings[1] = "delete";
      strings[2] = "del";
      v42.addAliases(strings);
      return v4;
   }

   public ListSetting<T> setShouldSerialize(boolean flag) {
      return (ListSetting<T>)super.setShouldSerialize(flag);
   }

   public boolean contains(T t) {
      return this.getList().contains(t);
   }

   public boolean removeAll(T... ts) {
      boolean flag;
      if ((flag = this.getList().removeAll(Arrays.asList(ts))) && super.consumer != null) {
         super.consumer.accept(this.getValue());
      }

      return flag;
   }

   public abstract JsonElement serializeElement(T t);

   public ListSetting(String str, String str2, boolean flag, Collection<T> collection) {
      super(str, str2, new ListSetting$ListHolder<>(new AtomicBoolean(true), collection));

      this.toggleable = flag;
      super.defaultValue = new ListSetting$ListHolder(new AtomicBoolean(true), List.copyOf(collection));
   }

   public boolean addAll(T... ts) {
      boolean flag;
      if ((flag = this.getList().addAll(Arrays.asList((T[])ts))) && super.consumer != null) {
         super.consumer.accept(this.getValue());
      }

      return flag;
   }

   public ListSetting$ListHolder<T> parseValue(String str, boolean flag) {
      if (str.startsWith("[") && str.endsWith("]")) {
         int n = 1;
         n = str.length();
         str = str.substring(1, n - 1);
      }

      ArrayList list = new ArrayList();
      String[] strings;
      int n2 = (strings = str.split(",")).length;

      for (int i = 0; i < n2; i++) {
         String str2 = strings[i];
         Object obj;
         if ((obj = this.parseElement(str2)) != null) {
            list.add(obj);
         }
      }

      if (flag) {
         Iterator it = list.iterator();

         while (it.hasNext()) {
            Object obj2 = it.next();
            this.add((T)obj2);
         }
      }

      return new ListSetting$ListHolder<>(((ListSetting$ListHolder)this.getValue()).toggled(), list);
   }

   public ListSetting(String str, String str2, T... ts) {
      this(str, str2, new ArrayList<>(List.of((T[])ts)));
   }

   @Override
   public JsonElement serializeValue() {
      JsonObject json;
      (json = new JsonObject()).addProperty("toggled", ((ListSetting$ListHolder)this.getValue()).toggled().get());
      JsonArray array = new JsonArray();
      Iterator it = this.getList().iterator();

      while (it.hasNext()) {
         Object obj = it.next();
         JsonElement element;
         if ((element = this.serializeElement((T)obj)) == null) {
         } else {
            array.add(element);
         }
      }

      json.add("list", array);
      return json;
   }

   public String[] getElementAttributes(T t) {
      if (t == null) {
         return new String[]{"Name"};
      } else {
         return new String[]{this.getElementDisplayName((T)t)};
      }
   }

   public boolean remove(T t) {
      boolean flag;
      if ((flag = this.getList().remove(t)) && super.consumer != null) {
         super.consumer.accept(this.getValue());
      }

      return flag;
   }

   public ListSetting<T> onChange(Consumer<ListSetting$ListHolder<T>> consumer) {
      return (ListSetting<T>)super.onChange(consumer);
   }

   public ListSetting(String str, String str2, boolean flag, T... ts) {
      this(str, str2, flag, new ArrayList<>(List.of((T[])ts)));
   }

   public AbstractCommand createListCommand(AbstractCommand cmd) {
      return new ListSetting$5(this, cmd, "list", "Lists the elements of the list");
   }

   public void clear() {
      this.getList().clear();
      if (super.consumer != null) {
         super.consumer.accept(this.getValue());
      }
   }

   public String getDisplayString() {
      return super.attachedFeature != null ? super.attachedFeature.getDisplayName() + " " + this.getDisplayName() : this.getDisplayName();
   }

   @Override
   public boolean deserializeValue(JsonElement element) {
      JsonPrimitive jsonPrimitive;
      if (element instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)element).isBoolean()) {
         this.setToggled(jsonPrimitive.getAsBoolean());
      } else {
         if (!(element instanceof JsonObject)) {
            return false;
         }

         JsonObject json;
         if ((json = (JsonObject)element).has("toggled")) {
            this.setToggled(json.get("toggled").getAsBoolean());
         }

         if (json.has("list")) {
            this.clear();
            Iterator it = json.getAsJsonArray("list").iterator();

            while (it.hasNext()) {
               JsonElement element2 = (JsonElement)it.next();
               Object obj;
               if ((obj = this.deserializeElement(element2)) == null) {
               } else {
                  this.add((T)obj);
               }
            }
         }
      }

      return true;
   }

   public ListSetting<T> setHidden(boolean flag) {
      return (ListSetting<T>)super.setHidden(flag);
   }

   public ListSetting<T> onChange(Runnable task) {
      return (ListSetting<T>)super.onChange(task);
   }

   public AbstractCommand createAddCommand(AbstractCommand cmd) {
      return new ListSetting$3(this, cmd, "add", "Adds to the list");
   }

   @Override
   public String getDisplayValue() {
      return ((ListSetting$ListHolder)this.getValue()).toggled().toString();
   }

   @Override
   public void reset(boolean flag) {
      this.setToggled(((ListSetting$ListHolder)this.getDefaultValue()).toggled().get());
      this.getList().clear();
      this.getList().addAll(((ListSetting$ListHolder)this.getDefaultValue()).list());
      Iterator it;
      if (flag) {
         for (it = super.subSettings.iterator(); it.hasNext(); ) {
            Setting setting = (Setting)it.next();
            setting.reset(true);
         }
      }
   }

   public Collection<T> getPossibleElements() {
      return null;
   }

   public abstract String getElementDisplayName(T t);

   public ListSetting(String str, String str2, Collection<T> collection) {
      this(str, str2, false, collection);
   }

   public void setToggled(boolean flag) {
      ((ListSetting$ListHolder)this.getValue()).toggled().set(flag);
   }

   public boolean isToggleable() {
      return this.toggleable;
   }

   public abstract T parseElement(String str);

   @Override
   public Iterator<T> iterator() {
      return this.getList().iterator();
   }

   public boolean isToggled() {
      if (this.toggleable && !((ListSetting$ListHolder)this.getValue()).toggled().get()) {
         return false;
      }

      return true;
   }

   public ListSetting<T> setVisibility(BooleanSupplier booleanSupplier) {
      return (ListSetting<T>)super.setVisibility(booleanSupplier);
   }

   public abstract T deserializeElement(JsonElement element);
}
