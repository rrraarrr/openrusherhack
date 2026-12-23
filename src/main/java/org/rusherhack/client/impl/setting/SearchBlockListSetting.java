package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.manager.BlockListCommand;
import org.rusherhack.client.impl.module.render.Search;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.setting.BlockListSetting;
import org.rusherhack.core.command.AbstractCommand;

public final class SearchBlockListSetting extends BlockListSetting {
   private final HashMap<Block, Integer> blockMap;
   public final Search search;

   public int getBlockColor(Block block) {
      return this.blockMap.getOrDefault(block, this.search.getBlockColor(block));
   }

   public SearchBlockListSetting(Search search2, String str, String str2) {
      super(str, str2, true, new Block[]{Blocks.NETHER_PORTAL, Blocks.END_PORTAL});
      this.search = search2;
      this.blockMap = new HashMap<>();
      this.onChange(a -> {
         if (this.search.searchChunkProcessor.isActive()) {
            RusherHackClient.rusherHackClient.getChunkProcessorImpl().reloadChunks();
         }
      });
   }

   @Override
   public Block deserializeElement(JsonElement element) {
      JsonObject json;
      if (!(element instanceof JsonObject) || !(json = (JsonObject)element).has("block")) {
         return null;
      }

      Block block;
      if ((block = super.deserializeElement(json.get("block"))) == null) {
         return null;
      }

      if (json.has("color")) {
         this.blockMap.put(block, json.get("color").getAsInt());
      }

      return block;
   }

   @Override
   public String[] getElementAttributes(Block block) {
      if (block == null) {
         String[] strings = new String[]{"Block", null};
         strings[1] = "Color";
         return strings;
      } else {
         int n = this.getBlockColor(block);
         String[] strings2 = new String[]{this.getElementDisplayName(block), null};
         strings2[1] = Integer.toHexString(n);
         return strings2;
      }
   }

   @Override
   public AbstractCommand createAddCommand(AbstractCommand cmd) {
      return new BlockListCommand(this, cmd, "add", "Adds a block to the list");
   }

   public boolean addBlock(Block block) {
      return super.add(block);
   }

   @Override
   public void clear() {
      this.blockMap.clear();
      super.clear();
   }

   @Override
   public void reset(boolean flag) {
      super.reset(flag);
      this.blockMap.clear();
   }

   @Override
   public JsonElement serializeElement(Block block) {
      JsonElement element = super.serializeElement(block);
      JsonObject json = new JsonObject();
      json.add("block", element);
      json.addProperty("color", this.getBlockColor(block));
      return json;
   }

   public void addBlockWithColor(Block block, int n) {
      if (this.addBlock(block)) {
         this.blockMap.put(block, n);
      }
   }

   @Override
   public boolean add(net.minecraft.world.level.block.Block block) { return this.addBlock(block); }
}
