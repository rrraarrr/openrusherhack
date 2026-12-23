package org.rusherhack.client.api.setting;

import org.rusherhack.client.api.feature.command.arg.ItemReference;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class ItemListSetting$1 extends AbstractCommand {
   public final ItemListSetting this$0;

   public ItemListSetting$1(ItemListSetting itemListSetting, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.this$0 = itemListSetting;
   }

   @CommandExecutor
   @CommandExecutor$Argument("item")
   public String add(ItemReference itemReference) {
      String str = itemReference.description();
      this.this$0.addAll(itemReference.items());
      Object[] args = new Object[]{str, null};
      args[1] = this.this$0.getDisplayString();
      return String.format("Added item %s to the %s list", args);
   }
}
