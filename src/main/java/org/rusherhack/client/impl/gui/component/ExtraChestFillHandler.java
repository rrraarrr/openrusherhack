package org.rusherhack.client.impl.gui.component;
import org.rusherhack.client.impl.util.enums.ExtraChestMode;
import org.rusherhack.client.impl.module.misc.ExtraChest;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.utils.ContainerUtils;

public final class ExtraChestFillHandler extends ExtraChestHandlerBase {
   public final ExtraChest extraChest;

   public ExtraChestFillHandler(ExtraChest extraChest2) {
      super(extraChest2, ExtraChestMode.DROP, extraChest2.dropMode, extraChest2.dropBlacklist, extraChest2.dropWhitelist, extraChest2.dropDelay);
      this.extraChest = extraChest2;
   }

   @Override
   public void processContainer(AbstractContainerMenu abstractContainerMenu) {
      if (ContainerUtils.isContainerEmpty(abstractContainerMenu)) {
         this.extraChest.extraChestMode = ExtraChestMode.OFF;
      } else {
         ContainerUtils.loopContainer(abstractContainerMenu, (a, b) -> {
            if (!super.timer.ticksPassed(this.extraChest.dropDelay.getValue())) {
               return true;
            }

            if (!this.shouldProcessItem(b)) {
               return false;
            }

            Globals.mc.gameMode.handleInventoryMouseClick(abstractContainerMenu.containerId, a, 0, ClickType.PICKUP, Globals.mc.player);
            Globals.mc.gameMode.handleInventoryMouseClick(abstractContainerMenu.containerId, -999, 0, ClickType.PICKUP, Globals.mc.player);
            super.timer.reset();
            return false;
         });
      }
   }
}
