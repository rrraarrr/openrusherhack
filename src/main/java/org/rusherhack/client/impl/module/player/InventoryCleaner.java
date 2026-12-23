package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.config.ItemListConfig;
import org.rusherhack.client.impl.util.ItemListEntry;
import java.util.Iterator;
import java.util.function.BiFunction;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ItemListSetting;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.ListSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class InventoryCleaner extends ToggleableModule {
   private final ListSetting<Item> blacklist = new ItemListSetting("Blacklist").setVisibility(() -> this.mode.getValue().equals(InventoryCleanerMode.BLACKLIST));
   private final BooleanSetting hotbar = new BooleanSetting("Hotbar", "Clean items from hotbar slots", true);
   private final BooleanSetting inventory = new BooleanSetting("Inventory", "Run while the inventory is open", true);
   private final Timer timer = new Timer();
   private final BooleanSetting craftingTable = new BooleanSetting("CraftingTable", "Run while in a crafting table", true);
   private final NullSetting screens = new NullSetting("Screens", "Choose what screens the inventory cleaner will run in");
   private final BooleanSetting containers = new BooleanSetting("Containers", "Run while inside containers", false);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 1, 0, 20);
   private final ListSetting<Item> whitelist = new ItemListSetting("Whitelist").setVisibility(() -> this.mode.getValue().equals(InventoryCleanerMode.WHITELIST));
   private final EnumSetting<InventoryCleanerMode> mode = new EnumSetting<>("Mode", InventoryCleanerMode.BLACKLIST);

   private boolean shouldCleanItem(ItemStack stack) {
      if (this.mode.getValue().equals(InventoryCleanerMode.BLACKLIST)) {
         return this.blacklist.contains(stack.getItem());
      } else if (!this.whitelist.contains(stack.getItem())) {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      AbstractContainerMenu abstractContainerMenu = Globals.mc.player.containerMenu;
      if (this.isScreenAllowed(abstractContainerMenu)) {
         BiFunction<Integer, ItemStack, Boolean> biFunction = (a, b) -> {
            if (!b.isEmpty() && this.shouldCleanItem(b) && this.timer.ticksPassed(this.delay.getValue())) {
               if (Globals.mc.player.hasContainerOpen()) {
                  a = Integer.valueOf(a - 9) + (abstractContainerMenu.slots.size() - 36);
               }

               MultiPlayerGameMode multiPlayerGameMode = Globals.mc.gameMode;
               int n = abstractContainerMenu.containerId;
               int n2 = a;
               multiPlayerGameMode.handleInventoryMouseClick(n, n2, 1, ClickType.THROW, Globals.mc.player);
               this.timer.reset();
            }

            return false;
         };
         InventoryUtils.loopInventory(biFunction, true, false, (Boolean)this.hotbar.getValue(), false);
      }
   }

   public InventoryCleaner() {
      super("InventoryCleaner", "Cleans your inventory of items you specify", ModuleCategory.PLAYER);
      this.screens.addSubSettings(this.inventory, this.craftingTable, this.containers);
      this.registerSettings(this.mode, this.whitelist, this.blacklist, this.delay, this.hotbar, this.screens);
      ItemListConfig itemListConfig = new ItemListConfig("inventorycleaner", "whitelist");
      ItemListConfig itemListConfig2 = new ItemListConfig("inventorycleaner", "blacklist");
      if (itemListConfig.getFile().exists()) {
         itemListConfig.read(itemListConfig);
         Iterator it = itemListConfig.getItems().iterator();

         while (it.hasNext()) {
            ItemListEntry itemListEntry = (ItemListEntry)it.next();
            this.whitelist.add(itemListEntry.getItem());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.whitelist);
      }

      if (itemListConfig2.getFile().exists()) {
         itemListConfig2.read(itemListConfig2);
         Iterator it2 = itemListConfig2.getItems().iterator();

         while (it2.hasNext()) {
            ItemListEntry itemListEntry2 = (ItemListEntry)it2.next();
            this.blacklist.add(itemListEntry2.getItem());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.blacklist);
      }
   }

   private boolean isScreenAllowed(AbstractContainerMenu abstractContainerMenu) {
      if (!(Globals.mc.screen instanceof AbstractContainerScreen)) {
         return true;
      } else if (abstractContainerMenu instanceof InventoryMenu) {
         return (Boolean)this.inventory.getValue();
      } else {
         return abstractContainerMenu instanceof CraftingMenu ? (Boolean)this.craftingTable.getValue() : (Boolean)this.containers.getValue();
      }
   }
}
