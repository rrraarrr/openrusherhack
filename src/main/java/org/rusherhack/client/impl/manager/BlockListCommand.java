package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.setting.SearchBlockListSetting;

import java.awt.Color;
import java.util.Optional;
import net.minecraft.world.level.block.Block;
import org.rusherhack.client.api.feature.command.arg.BlockReference;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class BlockListCommand extends AbstractCommand {
   public final SearchBlockListSetting searchBlockListSetting;

   public BlockListCommand(SearchBlockListSetting searchBlockListSetting2, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.searchBlockListSetting = searchBlockListSetting2;
   }

   @CommandExecutor
   @CommandExecutor$Argument({"block", "color"})
   public String addBlock(BlockReference blockReference, Optional<Color> opt) {
      String str = blockReference.description();
      Block[] blocks;
      int n = (blocks = blockReference.blocks()).length;

      for (int i = 0; i < n; ) {
         Block block = blocks[i];
         int n2 = opt.map(Color::getRGB).orElseGet(() -> this.searchBlockListSetting.search.getBlockColor(block));
         i++;
         this.searchBlockListSetting.addBlockWithColor(block, n2);
      }

      Object[] args = new Object[]{str, null};
      args[1] = this.searchBlockListSetting.getDisplayString();
      return String.format("Added block %s to the %s list", args);
   }
}
