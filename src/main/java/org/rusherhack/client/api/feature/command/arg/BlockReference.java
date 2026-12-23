package org.rusherhack.client.api.feature.command.arg;

import net.minecraft.world.level.block.Block;

public record BlockReference(Block[] blockArray, String text) {
   public String description() {
      return this.text;
   }

   public BlockReference(Block block) {
      this(new Block[]{block}, block.getName().getString());

   }

   public Block[] blocks() {
      return this.blockArray;
   }
}
