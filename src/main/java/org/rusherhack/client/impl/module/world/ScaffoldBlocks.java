package org.rusherhack.client.impl.module.world;
public enum ScaffoldBlocks {
   ALL,
   BLACKLIST,
   WHITELIST;

   private static final ScaffoldBlocks[] $VALUES = $values();

   static {
   }

   private static ScaffoldBlocks[] $values() {
      ScaffoldBlocks[] scaffoldBlocksArray = new ScaffoldBlocks[]{ALL, null, null};
      scaffoldBlocksArray[1] = BLACKLIST;
      scaffoldBlocksArray[2] = WHITELIST;
      return scaffoldBlocksArray;
   }
}
