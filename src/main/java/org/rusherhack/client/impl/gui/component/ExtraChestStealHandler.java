package org.rusherhack.client.impl.gui.component;
import org.rusherhack.client.impl.util.enums.ExtraChestMode;
import org.rusherhack.client.impl.module.misc.ExtraChest;

import java.util.function.BiFunction;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.utils.ContainerUtils;
import org.rusherhack.client.api.utils.InventoryUtils;

public final class ExtraChestStealHandler extends ExtraChestHandlerBase {
   public final ExtraChest extraChest;

   @Override
   public void processContainer(AbstractContainerMenu abstractContainerMenu) {
      if (!ContainerUtils.isContainerFull(abstractContainerMenu) && !InventoryUtils.isInventoryEmpty()) {
         BiFunction<Integer, ItemStack, Boolean> biFunction = (a, b) -> {
            if (!super.timer.ticksPassed(this.extraChest.fillDelay.getValue())) {
               return true;
            }

            if (!this.shouldProcessItem(b)) {
               return false;
            }

            if (!abstractContainerMenu.getSlot(0).mayPlace(b)) {
               return false;
            }

            Globals.mc.gameMode.handleInventoryMouseClick(abstractContainerMenu.containerId, a + abstractContainerMenu.slots.size() - 45, 0, ClickType.QUICK_MOVE, Globals.mc.player);
            super.timer.reset();
            return false;
         };
         InventoryUtils.loopInventory(biFunction, true, false, true, false);
      } else {
         this.extraChest.extraChestMode = ExtraChestMode.OFF;
      }
   }

   public ExtraChestStealHandler(ExtraChest extraChest2) {
      super(extraChest2, ExtraChestMode.FILL, extraChest2.fillMode, extraChest2.fillBlacklist, extraChest2.fillWhitelist, extraChest2.fillDelay);
      this.extraChest = extraChest2;
   }
}
