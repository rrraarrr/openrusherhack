package org.rusherhack.client.api.setting;

import org.rusherhack.client.api.feature.command.arg.ItemReference;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class ItemListSetting$2 extends AbstractCommand {
   public final ItemListSetting this$0;

   @CommandExecutor
   @CommandExecutor$Argument("item")
   public String remove(ItemReference itemReference) {
      String str = itemReference.description();
      if (this.this$0.removeAll(itemReference.items())) {
         Object[] args = new Object[]{str, null};
         args[1] = this.this$0.getDisplayString();
         return String.format("Removed item %s from the %s list", args);
      } else {
         Object[] args2 = new Object[]{str, null};
         args2[1] = this.this$0.getDisplayString();
         return String.format("%s was not found in the %s list", args2);
      }
   }

   public ItemListSetting$2(ItemListSetting itemListSetting, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.this$0 = itemListSetting;
   }
}
