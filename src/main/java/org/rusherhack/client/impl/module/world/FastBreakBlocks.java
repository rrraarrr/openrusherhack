package org.rusherhack.client.impl.module.world;
public enum FastBreakBlocks {
   ALL,
   BLACKLIST,
   WHITELIST;

   private static final FastBreakBlocks[] $VALUES = $values();

   private static FastBreakBlocks[] $values() {
      FastBreakBlocks[] fastBreakBlocksArray = new FastBreakBlocks[]{ALL, null, null};
      fastBreakBlocksArray[1] = BLACKLIST;
      fastBreakBlocksArray[2] = WHITELIST;
      return fastBreakBlocksArray;
   }

   static {
   }
}
