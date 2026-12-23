package org.rusherhack.client.impl.util.enums;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.rusherhack.client.api.Globals;

public enum HoleBlockType {
   BEDROCK,
   OBSIDIAN;

   private static final HoleBlockType[] $VALUES = $values();

   public static HoleBlockType classifyBlock(BlockPos pos) {
      Block block = Globals.mc.level.getBlockState(pos.below()).getBlock();
      Block block2 = Globals.mc.level.getBlockState(pos.offset(0, 0, -1)).getBlock();
      Block block3 = Globals.mc.level.getBlockState(pos.offset(1, 0, 0)).getBlock();
      Block block4 = Globals.mc.level.getBlockState(pos.offset(0, 0, 1)).getBlock();
      Block block5 = Globals.mc.level.getBlockState(pos.offset(-1, 0, 0)).getBlock();
      return block.equals(Blocks.BEDROCK)
            && block2.equals(Blocks.BEDROCK)
            && block3.equals(Blocks.BEDROCK)
            && block4.equals(Blocks.BEDROCK)
            && block5.equals(Blocks.BEDROCK)
         ? BEDROCK
         : OBSIDIAN;
   }

   static {
   }

   private static HoleBlockType[] $values() {
      HoleBlockType[] holeBlockTypes = new HoleBlockType[]{BEDROCK, null};
      holeBlockTypes[1] = OBSIDIAN;
      return holeBlockTypes;
   }
}
