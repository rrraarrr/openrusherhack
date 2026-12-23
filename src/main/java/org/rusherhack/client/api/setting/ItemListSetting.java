package org.rusherhack.client.api.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import org.rusherhack.client.api.utils.registry.ItemRegistry;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.setting.ListSetting;

public class ItemListSetting extends ListSetting<Item> {
   public String[] getElementAttributes(Item item) {
      if (item == null) {
         return new String[]{"Item"};
      } else {
         return new String[]{this.getElementDisplayName(item)};
      }
   }

   @Override
   public AbstractCommand createAddCommand(AbstractCommand cmd) {
      return new ItemListSetting$1(this, cmd, "add", "Adds an item to the list");
   }

   public Item parseElement(String str) {
      Item[] items;
      return (items = ItemRegistry.getItems(str)).length == 0 ? null : items[0];
   }

   public JsonElement serializeElement(Item item) {
      return new JsonPrimitive(ItemRegistry.getID(item));
   }

   @Override
   public AbstractCommand createCommand(AbstractCommand cmd) {
      return super.createCommand(cmd);
   }

   public String getElementDisplayName(Item item) {
      return Component.translatable(item.getDescriptionId()).getString();
   }

   @Override
   public AbstractCommand createRemoveCommand(AbstractCommand cmd) {
      ItemListSetting$2 v2;
      ItemListSetting$2 v22 = v2 = new ItemListSetting$2(this, cmd, "remove", "Removes an item from the list");
      String[] strings = new String[]{"rm", null, null};
      strings[1] = "delete";
      strings[2] = "del";
      v22.addAliases(strings);
      return v2;
   }

   public Item deserializeElement(JsonElement element) {
      JsonPrimitive jsonPrimitive;
      return element instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)element).isString() ? this.parseElement(jsonPrimitive.getAsString()) : null;
   }

   @Override
   public Collection<Item> getPossibleElements() {
      return ItemRegistry.ITEMS.values();
   }

   public ItemListSetting(String str, String str2, Item... items) {
      super(str, str2, new HashSet<>(List.of(items)));
   }

   public ItemListSetting(String str, Item... items) {
      super(str, "", new HashSet<>(List.of(items)));
   }

   @Override
   public AbstractCommand createListCommand(AbstractCommand cmd) {
      return new ItemListSetting$3(this, cmd, "list", "List the items in the list");
   }

   public ItemListSetting(String str, String str2, boolean flag, Item... items) {
      super(str, str2, flag, new HashSet<>(List.of(items)));
   }
}
