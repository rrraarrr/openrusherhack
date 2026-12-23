package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.setting.SearchItemListSetting;

import java.awt.Color;
import java.util.Optional;
import net.minecraft.world.item.Item;
import org.rusherhack.client.api.feature.command.arg.ItemReference;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class ItemListCommand extends AbstractCommand {
   public final SearchItemListSetting searchItemListSetting;

   @CommandExecutor
   @CommandExecutor$Argument({"item", "color"})
   public String addItem(ItemReference itemReference, Optional<Color> opt) {
      String str = itemReference.description();
      Item[] items;
      int n = (items = itemReference.items()).length;

      for (int i = 0; i < n; ) {
         Item item = items[i];
         int n2 = opt.map(Color::getRGB).orElseGet(this.searchItemListSetting.search.colorSetting::getValueRGB);
         i++;
         this.searchItemListSetting.addItemWithColor(item, n2);
      }

      Object[] args = new Object[]{str, null};
      args[1] = this.searchItemListSetting.getDisplayString();
      return String.format("Added item %s to the %s list", args);
   }

   public ItemListCommand(SearchItemListSetting searchItemListSetting2, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.searchItemListSetting = searchItemListSetting2;
   }
}
