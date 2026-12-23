package org.rusherhack.client.impl.events.game;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.Event;
import org.rusherhack.core.setting.Setting;

public final class EventUseItemFinish extends Event {
   private final ItemStack itemStack;
   private final LivingEntity livingEntity;

   @Override
   public Stage getPreferredStage() {
      return Stage.ON;
   }

   public LivingEntity getLivingEntity() {
      return this.livingEntity;
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public EventUseItemFinish(LivingEntity living, ItemStack stack) {
      super();

      this.livingEntity = living;
      this.itemStack = stack;
   }
}
