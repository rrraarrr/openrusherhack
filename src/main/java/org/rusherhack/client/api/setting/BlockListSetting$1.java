package org.rusherhack.client.api.setting;

import org.rusherhack.client.api.feature.command.arg.BlockReference;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class BlockListSetting$1 extends AbstractCommand {
   public final BlockListSetting this$0;

   public BlockListSetting$1(BlockListSetting blockListSetting, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.this$0 = blockListSetting;
   }

   @CommandExecutor
   @CommandExecutor$Argument("block")
   public String addBlock(BlockReference blockReference) {
      String str = blockReference.description();
      this.this$0.addAll(blockReference.blocks());
      Object[] args = new Object[]{str, null};
      args[1] = this.this$0.getDisplayString();
      return String.format("Added block %s to the %s list", args);
   }
}
