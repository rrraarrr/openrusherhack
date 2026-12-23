package org.rusherhack.client.api.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import net.minecraft.world.level.block.Block;
import org.rusherhack.client.api.utils.registry.BlockRegistry;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.setting.ListSetting;

public class BlockListSetting extends ListSetting<Block> {
   public Block parseElement(String str) {
      Block[] blocks;
      return (blocks = BlockRegistry.getBlocks(str)).length == 0 ? null : blocks[0];
   }

   public String[] getElementAttributes(Block block) {
      if (block == null) {
         return new String[]{"Block"};
      } else {
         return new String[]{this.getElementDisplayName(block)};
      }
   }

   @Override
   public AbstractCommand createListCommand(AbstractCommand cmd) {
      return new BlockListSetting$3(this, cmd, "list", "List the blocks in the list");
   }

   @Override
   public AbstractCommand createRemoveCommand(AbstractCommand cmd) {
      BlockListSetting$2 v2;
      BlockListSetting$2 v22 = v2 = new BlockListSetting$2(this, cmd, "remove", "Removes a block from the list");
      String[] strings = new String[]{"rm", null, null};
      strings[1] = "delete";
      strings[2] = "del";
      v22.addAliases(strings);
      return v2;
   }

   @Override
   public Collection<Block> getPossibleElements() {
      return BlockRegistry.BLOCKS.values();
   }

   public String getElementDisplayName(Block block) {
      return block.getName().getString();
   }

   @Override
   public AbstractCommand createCommand(AbstractCommand cmd) {
      return super.createCommand(cmd);
   }

   public BlockListSetting(String str, String str2, Block... blocks) {
      super(str, str2, new HashSet<>(List.of(blocks)));
   }

   @Override
   public AbstractCommand createAddCommand(AbstractCommand cmd) {
      return new BlockListSetting$1(this, cmd, "add", "Adds a block to the list");
   }

   public Block deserializeElement(JsonElement element) {
      JsonPrimitive jsonPrimitive;
      return element instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)element).isString() ? this.parseElement(jsonPrimitive.getAsString()) : null;
   }

   public BlockListSetting(String str, Block... blocks) {
      super(str, "", new HashSet<>(List.of(blocks)));
   }

   public JsonElement serializeElement(Block block) {
      return new JsonPrimitive(BlockRegistry.getID(block));
   }

   public BlockListSetting(String str, String str2, boolean flag, Block... blocks) {
      super(str, str2, flag, new HashSet<>(List.of(blocks)));
   }
}
