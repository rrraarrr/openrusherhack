package org.rusherhack.client.api.setting;

import org.rusherhack.client.api.feature.command.arg.BlockReference;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class BlockListSetting$2 extends AbstractCommand {
   public final BlockListSetting this$0;

   public BlockListSetting$2(BlockListSetting blockListSetting, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.this$0 = blockListSetting;
   }

   @CommandExecutor
   @CommandExecutor$Argument("block")
   public String removeBlock(BlockReference blockReference) {
      String str = blockReference.description();
      if (this.this$0.removeAll(blockReference.blocks())) {
         Object[] args = new Object[]{str, null};
         args[1] = this.this$0.getDisplayString();
         return String.format("Removed block %s from the %s list", args);
      } else {
         Object[] args2 = new Object[]{str, null};
         args2[1] = this.this$0.getDisplayString();
         return String.format("%s was not found in the %s list", args2);
      }
   }
}
