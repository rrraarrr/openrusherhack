package org.rusherhack.client.impl.command.arg;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.level.block.Block;
import org.rusherhack.client.api.feature.command.arg.BlockReference;
import org.rusherhack.client.api.utils.registry.BlockRegistry;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class BlockReferenceArg implements IArg<BlockReference> {

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();

      for (String[] strings : BlockRegistry.WILD_CARDS.keySet()) {
         int n = strings.length;

         for (int i = 0; i < n; i++) {
            String str2;
            if ((str2 = strings[i]).toLowerCase().contains(str.toLowerCase())) {
               list.add(str2);
               break;
            }
         }
      }

      Iterator it = BlockRegistry.BLOCKS.keySet().iterator();

      while (it.hasNext()) {
         String str3;
         if ((str3 = (String)it.next()).contains(str.toLowerCase())) {
            list.add(str3);
         }
      }

      return list;
   }

   public BlockReference parseBlockReference(CommandProcessingSink sink, String str) {
      Block[] blocks;
      if ((blocks = BlockRegistry.getBlocks(str)).length == 0) {
         throw new ArgumentException("Unknown block: " + str);
      } else {
         return new BlockReference(blocks, str);
      }
   }
   public org.rusherhack.client.api.feature.command.arg.BlockReference parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseBlockReference(_a0, _a1); }
}
