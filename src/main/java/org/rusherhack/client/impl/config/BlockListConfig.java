package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.util.BlockListEntry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.File;
import java.util.Iterator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

public final class BlockListConfig extends JsonListConfig<BlockListEntry> {
   public boolean containsBlock(Block block) {
      Iterator it = this.getItems().iterator();

      while (it.hasNext()) {
         if (((BlockListEntry)it.next()).block().equals(block)) {
            return true;
         }
      }

      return false;
   }

   public BlockListConfig(String str, File file) {
      super(str, file);
   }

   public BlockListConfig(String str, String str2) {
      super(str, str2);
   }

   public boolean removeBlock(Block block) {
      return this.getItems().removeIf(a -> {
         BlockListEntry blockListEntry = a;
         return blockListEntry.block().equals(block);
      });
   }

   public BlockListEntry deserializeBlock(JsonElement element) {
      JsonObject json = element.getAsJsonObject();
      Block block = BuiltInRegistries.BLOCK.get(Identifier.tryParse(json.get("block").getAsString())).get().value();
      return new BlockListEntry(block);
   }

   public void addBlock(Block block) {
      this.removeBlock(block);
      this.getItems().add(new BlockListEntry(block));
   }
   public org.rusherhack.client.impl.util.BlockListEntry fromJsonElement(com.google.gson.JsonElement _a0) { return this.deserializeBlock(_a0); }
}
