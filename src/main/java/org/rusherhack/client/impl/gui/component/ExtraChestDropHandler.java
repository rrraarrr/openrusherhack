package org.rusherhack.client.impl.gui.component;
import org.rusherhack.client.impl.util.enums.ExtraChestMode;
import org.rusherhack.client.impl.module.misc.ExtraChest;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.utils.ContainerUtils;
import org.rusherhack.client.api.utils.InventoryUtils;

public final class ExtraChestDropHandler extends ExtraChestHandlerBase {
   public final ExtraChest extraChest;

   public ExtraChestDropHandler(ExtraChest extraChest2) {
      super(extraChest2, ExtraChestMode.STEAL, extraChest2.stealMode, extraChest2.stealBlacklist, extraChest2.stealWhitelist, extraChest2.stealDelay);
      this.extraChest = extraChest2;
   }

   @Override
   public void processContainer(AbstractContainerMenu abstractContainerMenu) {
      if (!ContainerUtils.isContainerEmpty(abstractContainerMenu) && !InventoryUtils.isInventoryFull()) {
         ContainerUtils.loopContainer(abstractContainerMenu, (a, b) -> {
            if (!super.timer.ticksPassed(this.extraChest.stealDelay.getValue())) {
               return true;
            }

            if (!this.shouldProcessItem(b)) {
               return false;
            }

            Globals.mc.gameMode.handleInventoryMouseClick(abstractContainerMenu.containerId, a, 0, ClickType.QUICK_MOVE, Globals.mc.player);
            super.timer.reset();
            return false;
         });
      } else {
         this.extraChest.extraChestMode = ExtraChestMode.OFF;
      }
   }
}
