package org.rusherhack.client.impl.gui.component;
import org.rusherhack.client.impl.util.enums.ChestFilterMode;
import org.rusherhack.client.impl.util.enums.ExtraChestMode;
import org.rusherhack.client.impl.module.misc.ExtraChest;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.utils.ContainerUtils;
import org.rusherhack.core.event.listener.EventListener;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.ListSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.utils.Timer;

public abstract class ExtraChestHandlerBase implements EventListener {
   public final Timer timer;
   public final ExtraChest extraChest;
   private final ListSetting<Item> listSetting;
   private final NumberSetting<Integer> numberSetting;
   private final EnumSetting<ChestFilterMode> enumSetting;
   private final ListSetting<Item> listSetting2;
   private final ExtraChestMode extraChestMode;

   private boolean isManualAction() {
      return this.extraChest.extraChestMode.equals(this.extraChestMode);
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      AbstractContainerMenu abstractContainerMenu = ContainerUtils.getContainerMenu();
      if (this.extraChest.isSupportedScreen(Globals.mc.screen) && abstractContainerMenu != null) {
         this.processContainer(abstractContainerMenu);
         if (this.timer.ticksPassed(this.numberSetting.getValue())) {
            this.extraChest.extraChestMode = ExtraChestMode.OFF;
         }
      } else {
         this.extraChest.extraChestMode = ExtraChestMode.OFF;
      }
   }

   @Override
   public boolean isListening() {
      if (!this.extraChest.isListening() || !this.extraChest.mode.getValue().equals(this.extraChestMode) && !this.isManualAction()) {
         return false;
      }

      return true;
   }

   public abstract void processContainer(AbstractContainerMenu abstractContainerMenu);

   public ExtraChestHandlerBase(ExtraChest extraChest2, ExtraChestMode extraChestMode2, EnumSetting setting, ListSetting<Item> listSetting3, ListSetting listSetting4, NumberSetting setting2) {
      this.extraChest = extraChest2;
      this.timer = new Timer();
      this.extraChestMode = extraChestMode2;
      this.enumSetting = setting;
      this.listSetting2 = listSetting3;
      this.listSetting = listSetting4;
      this.numberSetting = setting2;
   }

   public boolean shouldProcessItem(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      }

      if (this.isManualAction()) {
         if ((Boolean)this.extraChest.search.getValue()
            && (Boolean)this.extraChest.filter.getValue()
            && this.extraChest.editBox != null
            && !this.extraChest.editBox.getValue().isBlank()
            && !this.extraChest.matchesSearch(stack)) {
            return false;
         }

         if (!(Boolean)this.extraChest.useConfigs.getValue()) {
            return true;
         }
      }

      boolean flag = this.enumSetting.getValue().equals(ChestFilterMode.BLACKLIST) && this.listSetting2.contains(stack.getItem());

      boolean flag2 = flag;
      if (this.enumSetting.getValue().equals(ChestFilterMode.WHITELIST) && !this.listSetting.contains(stack.getItem())) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag3 = flag;
      if (!flag2 && !flag3) {
         return true;
      } else {
         return false;
      }
   }
}
