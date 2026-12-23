package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.manager.ItemListCommand;
import org.rusherhack.client.impl.module.render.Search;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import net.minecraft.world.item.Item;
import org.rusherhack.client.api.setting.ItemListSetting;
import org.rusherhack.client.api.utils.registry.ItemRegistry;
import org.rusherhack.core.command.AbstractCommand;

public final class SearchItemListSetting extends ItemListSetting {
   private final HashMap<Item, Integer> itemMap;
   public final Search search;

   @Override
   public JsonElement serializeElement(Item item) {
      JsonElement element = super.serializeElement(item);
      JsonObject json = new JsonObject();
      json.add("item", element);
      json.addProperty("color", this.getItemColor(item));
      return json;
   }

   @Override
   public Item deserializeElement(JsonElement element) {
      JsonObject json;
      if (!(element instanceof JsonObject) || !(json = (JsonObject)element).has("item")) {
         return null;
      }

      Item item;
      if ((item = super.deserializeElement(json.get("item"))) == null) {
         return null;
      }

      if (json.has("color")) {
         this.itemMap.put(item, json.get("color").getAsInt());
      }

      return item;
   }

   public boolean addItem(Item item) {
      return super.add(item);
   }

   @Override
   public AbstractCommand createAddCommand(AbstractCommand cmd) {
      return new ItemListCommand(this, cmd, "add", "Adds an item to the list");
   }

   @Override
   public String[] getElementAttributes(Item item) {
      if (item == null) {
         String[] strings = new String[]{"Item", null};
         strings[1] = "Color";
         return strings;
      } else {
         int n = this.getItemColor(item);
         String[] strings2 = new String[]{this.getElementDisplayName(item), null};
         strings2[1] = Integer.toHexString(n);
         return strings2;
      }
   }

   public SearchItemListSetting(Search search, String str, String str2) {
      super(str, str2, true, ItemRegistry.getItems("shulkers"));
      this.search = search;
      this.itemMap = new HashMap<>();
   }

   @Override
   public void reset(boolean flag) {
      super.reset(flag);
      this.itemMap.clear();
   }

   public int getItemColor(Item item) {
      return this.itemMap.getOrDefault(item, this.search.colorSetting.getValueRGB());
   }

   @Override
   public void clear() {
      this.itemMap.clear();
      super.clear();
   }

   public void addItemWithColor(Item item, int n) {
      if (this.addItem(item)) {
         this.itemMap.put(item, n);
      }
   }

   @Override
   public boolean add(net.minecraft.world.item.Item item) { return this.addItem(item); }
}
