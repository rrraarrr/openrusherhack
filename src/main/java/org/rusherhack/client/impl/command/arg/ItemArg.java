package org.rusherhack.client.impl.command.arg;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.item.Item;
import org.rusherhack.client.api.utils.registry.ItemRegistry;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class ItemArg implements IArg<Item> {

   public Item parseItem(CommandProcessingSink sink, String str) {
      Item[] items;
      if ((items = ItemRegistry.getItems(str)).length == 0) {
         throw new ArgumentException("Unknown item: " + str);
      } else {
         return items[0];
      }
   }

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      Iterator it = ItemRegistry.ITEMS.keySet().iterator();

      while (it.hasNext()) {
         String str2;
         if ((str2 = (String)it.next()).contains(str.toLowerCase())) {
            list.add(str2);
         }
      }

      return list;
   }
   public net.minecraft.world.item.Item parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseItem(_a0, _a1); }
}
