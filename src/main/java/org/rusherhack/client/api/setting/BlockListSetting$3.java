package org.rusherhack.client.api.setting;

import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.world.level.block.Block;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;

public final class BlockListSetting$3 extends AbstractCommand {
   public final BlockListSetting this$0;

   @CommandExecutor
   private Component list() {
      MutableComponent component = Component.literal(", ");
      ArrayList list;
      (list = new ArrayList(this.this$0.getList())).sort(Comparator.comparing(this.this$0::getElementDisplayName));
      Object[] args = new Object[]{this.this$0.getDisplayString(), null};
      args[1] = list.size();
      MutableComponent component2 = Component.literal(String.format("%s {%s}: ", args));

      for (int i = 0; i < list.size(); ) {
         Block block = (Block)list.get(i);
         if (i != 0) {
            component2.append(component);
         }

         ShowText showText = new ShowText(Component.literal(block.getDescriptionId()));
         Style style = Style.EMPTY.withHoverEvent(showText).withColor(ChatFormatting.GREEN);
         MutableComponent component3 = Component.literal(this.this$0.getElementDisplayName(block)).withStyle(style);
         i++;
         component2.append(component3);
      }

      return component2;
   }

   public BlockListSetting$3(BlockListSetting blockListSetting, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.this$0 = blockListSetting;
   }
}
