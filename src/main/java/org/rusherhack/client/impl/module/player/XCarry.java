package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.util.switchmap.XCarrySwitchMap;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class XCarry extends ToggleableModule {
   private final BooleanSetting shiftClick = new BooleanSetting("ShiftClick", false);
   public final BooleanSetting armorSlots = new BooleanSetting("ArmorSlots", false);
   private final BooleanSetting cancel = new BooleanSetting("Cancel", false);
   public static XCarry INSTANCE;

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
net.minecraft.network.protocol.Packet<?> pkt = send.getPacket();
if (pkt instanceof net.minecraft.network.protocol.game.ServerboundContainerClosePacket closePkt
      && (closePkt.getContainerId() == 0 || this.cancel.getValue())) {
   send.setCancelled(true);
   return;
}
if (pkt instanceof net.minecraft.network.protocol.game.ServerboundContainerClickPacket clickPkt) {
   if (clickPkt.containerId() != 0) {
      return;
   }
   switch (XCarrySwitchMap.ints[clickPkt.clickType().ordinal()]) {
      case 1 -> {
         if (!this.shiftClick.getValue() || clickPkt.slotNum() < 9 || clickPkt.slotNum() >= 45) return;
         int empty = -1;
         for (int i = 1; i < 5; i++) {
            if (Globals.mc.player.inventoryMenu.getSlot(i).getItem().isEmpty()) {
               empty = i;
               break;
            }
         }
         if (empty == -1 || org.rusherhack.client.api.utils.ItemUtils.isArmor(Globals.mc.player.inventoryMenu.getSlot(clickPkt.slotNum()).getItem())) return;
         send.setCancelled(true);
         InventoryUtils.swapSlots(empty, InventoryUtils.invToHotbarSlot(clickPkt.slotNum()));
      }
      case 2 -> {
         if (!this.armorSlots.getValue() || clickPkt.slotNum() < 5 || clickPkt.slotNum() >= 9) return;
         if (this.isValidArmorSlot(clickPkt.slotNum())) return;
         int empty = InventoryUtils.findItem(ItemStack::isEmpty, true, true);
         if (empty == -1) return;
         send.setCancelled(true);
         InventoryUtils.clickSlot(empty, false);
         InventoryUtils.swapSlots(empty, InventoryUtils.invToHotbarSlot(clickPkt.slotNum()));
      }
      case 3 -> {
         if (!this.armorSlots.getValue() || clickPkt.slotNum() < 5 || clickPkt.slotNum() >= 9) return;
         if (this.isValidArmorSlot(clickPkt.slotNum())) return;
         send.setCancelled(true);
         InventoryUtils.swapSlots(InventoryUtils.hotbarToInvSlot(clickPkt.buttonNum()), InventoryUtils.invToHotbarSlot(clickPkt.slotNum()));
      }
   }
}
   }

   public XCarry() {
      super("XCarry", "Hold items in your crafting table slots", ModuleCategory.PLAYER);
      INSTANCE = this;
      this.registerSettings(this.cancel, this.shiftClick, this.armorSlots);
   }

   private boolean isValidArmorSlot(int n) {
      ItemStack stack;
      if (!(stack = Globals.mc.player.inventoryMenu.getSlot(n).getItem()).isEmpty()
         && InventoryUtils.getEquipmentSlot(n) != Globals.mc.player.getEquipmentSlotForItem(stack)) {
         return false;
      }

      return true;
   }
}
