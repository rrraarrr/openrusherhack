package org.rusherhack.client.impl.events.game;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.core.event.type.Event;

public final class EventItemTooltip extends Event {
   private final List<Component> componentList;
   private final ItemStack itemStack;

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public List<Component> getComponentList() {
      return this.componentList;
   }

   public EventItemTooltip(ItemStack stack, List<Component> list) {
      this.itemStack = stack;
      this.componentList = list;
   }
}
