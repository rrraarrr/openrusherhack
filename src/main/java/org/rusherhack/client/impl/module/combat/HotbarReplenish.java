package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.config.ItemListConfig;
import org.rusherhack.client.impl.util.ItemListEntry;
import java.util.Iterator;
import java.util.Queue;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ItemListSetting;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.ListSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class HotbarReplenish extends ToggleableModule {
   private final EnumSetting<HotbarReplenishMode> mode = new EnumSetting<>("Mode", HotbarReplenishMode.WHITELIST);
   private final ListSetting<Item> whitelist;
   private final WeakHashMap<Integer, Long> weakHashMap;
   private final Queue<Runnable> runnableQueue;
   private final BooleanSetting offhand = new BooleanSetting("Offhand", false);
   private final Timer timer = new Timer();
   private final BooleanSetting inventory = new BooleanSetting("Inventory", false);
   private final NumberSetting<Integer> threshold;
   private final BooleanSetting whileIdle = new BooleanSetting("WhileIdle", false);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 1, 0, 20);
   private final ListSetting<Item> blacklist = new ItemListSetting("Blacklist").setVisibility(() -> this.mode.getValue().equals(HotbarReplenishMode.BLACKLIST));
   private static final long j = 1200L;

   public HotbarReplenish() {
      super("HotbarReplenish", "Automatically replenishes items in your hotbar", ModuleCategory.COMBAT);
      Item[] items = new Item[]{Items.EXPERIENCE_BOTTLE, null, null, null, null, null, null, null};
      items[1] = Items.ENCHANTED_GOLDEN_APPLE;
      items[2] = Items.GOLDEN_APPLE;
      items[3] = Items.END_CRYSTAL;
      items[4] = Items.CHORUS_FRUIT;
      items[5] = Items.ENDER_PEARL;
      items[6] = Blocks.OBSIDIAN.asItem();
      items[7] = Blocks.ENDER_CHEST.asItem();
      this.whitelist = new ItemListSetting("Whitelist", items).setVisibility(() -> this.mode.getValue().equals(HotbarReplenishMode.WHITELIST));
      Integer n = 12;
      this.threshold = new NumberSetting<>("Threshold", n, 1, 63);
      this.runnableQueue = new ConcurrentLinkedQueue<>();
      this.weakHashMap = new WeakHashMap<>();
      this.registerSettings(this.mode, this.blacklist, this.whitelist, this.whileIdle, this.inventory, this.offhand, this.threshold, this.delay);
      ItemListConfig itemListConfig = new ItemListConfig("hotbarreplenish", "items");
      ItemListConfig itemListConfig2 = new ItemListConfig("hotbarreplenish", "blacklist");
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

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundContainerSetSlotPacket) {
         int n = ((ClientboundContainerSetSlotPacket)packet).getSlot();
         if (this.weakHashMap.containsKey(n)) {
            long l = this.weakHashMap.get(n);
            if (System.currentTimeMillis() - l <= j) {
               receive.setCancelled(true);
               return;
            }

            this.weakHashMap.remove(n);
         }
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      long l = 133371137333731L;
      if ((!(Globals.mc.screen instanceof AbstractContainerScreen) || (Boolean)this.inventory.getValue())
         && (!(Boolean)this.inventory.getValue() || Globals.mc.screen instanceof InventoryScreen || !(Globals.mc.screen instanceof AbstractContainerScreen))) {
         boolean flag = !this.runnableQueue.isEmpty();

         boolean flag2 = (boolean)flag;
         flag = flag2;

         Runnable task;
         while (flag && this.timer.ticksPassed(this.delay.getValue()) && (task = this.runnableQueue.poll()) != null) {
            flag = flag2;
            task.run();
            this.timer.reset();
         }

         if (!flag2) {
            if (!(Boolean)this.whileIdle.getValue() || !PlayerUtils.getInput().hasHorizontalInput()) {
               for (int i = 36; i <= (this.offhand.getValue() ? 45 : 44); i++) {
                  ItemStack stack = Globals.mc.player.inventoryMenu.getSlot(i).getItem();
                  if (this.shouldReplenish(stack)) {
                     int[] ints = new int[27];
                     int n = -1;
                     long l2 = 2098682185468072185L ^ l;
                     boolean flag3 = false;

                     for (int k = 9; k <= 35; k++) {
                        ItemStack stack2 = Globals.mc.player.inventoryMenu.getSlot(k).getItem();
                        if (ItemStack.isSameItemSameComponents(stack, stack2)) {
                           int count = stack2.getCount();
                           ints[k - 9] = count;
                           if (n == -1 || count < ints[n]) {
                              n = k - 9;
                           }

                           flag3 = true;
                        }
                     }

                     if (flag3) {
                        int n2 = stack.getMaxStackSize() - stack.getCount();
                        boolean flag4 = ints[n] > n2;

                        boolean flag5 = flag4;
                        int n3 = i;
                        int n4 = n;
                        this.weakHashMap.put(i, System.currentTimeMillis());
                        this.runnableQueue.add(() -> InventoryUtils.clickSlot(n4 + 9, false));
                        this.runnableQueue.add(() -> InventoryUtils.clickSlot(n3, false));
                        if (flag5) {
                           this.runnableQueue.add(() -> InventoryUtils.clickSlot(n4 + 9, false));
                        }

                        int n5;
                        int n6 = n5 = n2 - ints[n];
                        ints[n] = 0;
                        if (n6 <= 0) {
                           return;
                        }

                        int n7 = -1;
                        int n8;
                        n6 = n8 = 0;

                        while (true) {
                           if (n6 >= ints.length) {
                              n6 = n7;
                              break;
                           }

                           int n9;
                           if ((n9 = ints[n8]) >= n5) {
                              n7 = n8;
                              boolean flag6 = n9 > n5;

                              flag5 = flag6;
                              n6 = n7;
                              break;
                           }

                           n6 = ++n8;
                        }

                        if (n6 != -1) {
                           int n10 = n7 + 9;
                           this.runnableQueue.add(() -> InventoryUtils.clickSlot(n10, false));
                           this.runnableQueue.add(() -> InventoryUtils.clickSlot(n3, false));
                           if (flag5) {
                              this.runnableQueue.add(() -> InventoryUtils.clickSlot(n10, false));
                              return;
                           }
                        }
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public String getMetadata() {
      return String.valueOf(this.delay.getValue());
   }

   private boolean shouldReplenish(ItemStack stack) {
      if (!stack.isEmpty() && stack.getCount() <= this.threshold.getValue()) {
         Item item = stack.getItem();
         boolean flag = true;
         if (stack.getMaxStackSize() < this.threshold.getValue()) {
            boolean flag2 = stack.getCount() < stack.getMaxStackSize();

            flag = flag2;
         }

         if ((
               this.mode.getValue().equals(HotbarReplenishMode.WHITELIST) && this.whitelist.contains(item)
                  || this.mode.getValue().equals(HotbarReplenishMode.BLACKLIST) && !this.blacklist.contains(item)
            )
            && flag) {
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
