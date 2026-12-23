package org.rusherhack.client.impl.command.arg;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.item.Item;
import org.rusherhack.client.api.feature.command.arg.ItemReference;
import org.rusherhack.client.api.utils.registry.ItemRegistry;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class ItemReferenceArg implements IArg<ItemReference> {

   public ItemReference parseItemReference(CommandProcessingSink sink, String str) {
      Item[] items;
      if ((items = ItemRegistry.getItems(str)).length == 0) {
         throw new ArgumentException("Unknown item: " + str);
      } else {
         return new ItemReference(items, str);
      }
   }

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      Iterator it = ItemRegistry.WILD_CARDS.keySet().iterator();

      while (it.hasNext()) {
         String[] strings = (String[])it.next();
         int n = strings.length;

         for (int i = 0; i < n; i++) {
            String str2;
            if ((str2 = strings[i]).toLowerCase().contains(str.toLowerCase())) {
               list.add(str2);
               break;
            }
         }
      }

      Iterator it2 = ItemRegistry.ITEMS.keySet().iterator();

      while (it2.hasNext()) {
         String str3;
         if ((str3 = (String)it2.next()).contains(str.toLowerCase())) {
            list.add(str3);
         }
      }

      return list;
   }
   public org.rusherhack.client.api.feature.command.arg.ItemReference parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseItemReference(_a0, _a1); }
}
