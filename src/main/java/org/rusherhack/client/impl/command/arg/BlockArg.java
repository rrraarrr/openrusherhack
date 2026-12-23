package org.rusherhack.client.impl.command.arg;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.level.block.Block;
import org.rusherhack.client.api.utils.registry.BlockRegistry;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class BlockArg implements IArg<Block> {

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      Iterator it = BlockRegistry.BLOCKS.keySet().iterator();

      while (it.hasNext()) {
         String str2;
         if ((str2 = (String)it.next()).contains(str.toLowerCase())) {
            list.add(str2);
         }
      }

      return list;
   }

   public Block parseBlock(CommandProcessingSink sink, String str) {
      Block[] blocks;
      if ((blocks = BlockRegistry.getBlocks(str)).length == 0) {
         throw new ArgumentException("Unknown block: " + str);
      } else {
         return blocks[0];
      }
   }
   public net.minecraft.world.level.block.Block parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseBlock(_a0, _a1); }
}
