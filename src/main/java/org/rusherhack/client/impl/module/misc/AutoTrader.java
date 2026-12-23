package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.config.AutoTraderConfig;
import org.rusherhack.client.impl.util.AutoTraderVillagerCache;
import org.rusherhack.client.impl.util.AutoTraderWhitelistEntry;
import org.rusherhack.client.impl.util.enums.AutoTraderSkipReason;
import org.rusherhack.client.impl.command.AutoTraderCommand;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.StringJoiner;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen.TradeOfferButton;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.entity.npc.villager.VillagerTrades.ItemListing;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.gui.IMixinAbstractContainerScreen;
import org.rusherhack.client.api.accessors.gui.IMixinMerchantMenu;
import org.rusherhack.client.api.accessors.gui.IMixinMerchantScreen;
import org.rusherhack.client.api.accessors.gui.IMixinScreen;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.screen.EventScreen$BuildButtons;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.StringUtils;
import org.rusherhack.core.utils.Timer;

public final class AutoTrader extends ToggleableModule {
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private VillagerData villagerData;
   private int lastVillagerId;
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 3.0F, 0.1F, 6.0F);
   private Button button;
   private final BooleanSetting autoClose = new BooleanSetting("AutoClose", true);
   public final AutoTraderConfig autoTraderConfig;
   private final EnumSetting<AutoTraderMode> mode = new EnumSetting<>("Mode", AutoTraderMode.WHITELIST);
   public static AutoTrader INSTANCE;
   public final Int2ObjectMap<AutoTraderVillagerCache> villagerCache;
   private final BooleanSetting autoOpen = new BooleanSetting("AutoOpen", true);
   private final Timer timer = new Timer();
   private String lastDebugMessage;
   private final BooleanSetting booleanSetting;
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 1, 0, 20);
   private static final long k = 120000L;

   @Subscribe
   public void onUpdate(EventUpdate event) {
      AutoTrader autoTrader = null;
      Villager villager = null;
      MerchantOffer merchantOffer = null;
      long l = 64110733056943L;
      if (this.button != null) {
         Screen screen = Globals.mc.screen;
         if (Globals.mc.screen instanceof MerchantScreen) {
            MerchantScreen merchantScreen = (MerchantScreen)screen;
            int n = -1;
            TradeOfferButton[] tradeOfferButtons;
            int n2 = (tradeOfferButtons = ((IMixinMerchantScreen)merchantScreen).getTradeOfferButtons()).length;
            int n3;
            int n4 = n3 = 0;

            while (true) {
               if (n4 >= n2) {
                  autoTrader = this;
                  break;
               }

               TradeOfferButton tradeOfferButton;
               if ((tradeOfferButton = tradeOfferButtons[n3]).isFocused()) {
                  n = tradeOfferButton.getIndex() + ((IMixinMerchantScreen)merchantScreen).getScrollOff();
                  autoTrader = this;
                  break;
               }

               n4 = ++n3;
            }

            boolean flag = n >= 0 && ((MerchantMenu)merchantScreen.getMenu()).getOffers().size() > n;

            this.button.active = flag;
         }
      }

      if ((Boolean)this.autoOpen.getValue() && Globals.mc.screen == null) {
         Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
         if (this.mode.getValue() == AutoTraderMode.WHITELIST && this.autoTraderConfig.getItems().isEmpty()) {
            object2IntOpenHashMap.put(AutoTraderSkipReason.EMPTY_WHITELIST, 1);
            this.logSkipReasons(object2IntOpenHashMap);
            return;
         }

         Villager villager2 = null;
         Iterator it = WorldUtils.getEntities(a -> a instanceof Villager).iterator();

         while (true) {
            if (!it.hasNext()) {
               villager = villager2;
               break;
            }

            Entity entity;
            Villager villager3;
            VillagerData villagerData2 = (villager3 = (Villager)(entity = (Entity)it.next())).getVillagerData();
            if (this.villagerCache.containsKey(villager3.getId())) {
               AutoTraderVillagerCache autoTraderVillagerCache = (AutoTraderVillagerCache)this.villagerCache.get(villager3.getId());
               VillagerData villagerData3;
               if (System.currentTimeMillis() - autoTraderVillagerCache.time() <= k
                  && (villagerData3 = autoTraderVillagerCache.villagerData()).level() == villagerData2.level()
                  && villagerData3.profession().equals(villagerData2.profession())) {
                  AutoTraderSkipReason autoTraderSkipReason = AutoTraderSkipReason.ALREADY_CHECKED;
                  int n5 = object2IntOpenHashMap.getOrDefault(autoTraderSkipReason, 0);
                  object2IntOpenHashMap.put(autoTraderSkipReason, n5 + 1);
                  continue;
               }

               this.villagerCache.remove(villager3.getId());
            }

            if (villagerData2.profession() == VillagerProfession.NONE) {
               AutoTraderSkipReason autoTraderSkipReason2 = AutoTraderSkipReason.NO_PROFESSION;
               int n6 = object2IntOpenHashMap.getOrDefault(autoTraderSkipReason2, 0);
               object2IntOpenHashMap.put(autoTraderSkipReason2, n6 + 1);
            } else if (RaycastHelper.getDistanceToEntity(entity) > this.range.getValue()) {
               AutoTraderSkipReason autoTraderSkipReason3 = AutoTraderSkipReason.OUT_OF_RANGE;
               int n7 = object2IntOpenHashMap.getOrDefault(autoTraderSkipReason3, 0);
               object2IntOpenHashMap.put(autoTraderSkipReason3, n7 + 1);
            } else {
               Int2ObjectMap int2ObjectMap;
               if ((int2ObjectMap = VillagerTrades.TRADES.get(villagerData2.profession())) != null && !int2ObjectMap.isEmpty()) {
                  ArrayList list = new ArrayList();

                  for (int i = 0; i < villagerData2.level(); i++) {
                     ItemListing[] itemListings;
                     if ((itemListings = (ItemListing[])int2ObjectMap.get(i + 1)) != null) {
                        list.addAll(Arrays.asList(itemListings));
                     }
                  }

                  if (!list.isEmpty()) {
                     villager = villager2 = villager3;
                     break;
                  }

                  AutoTraderSkipReason autoTraderSkipReason4 = AutoTraderSkipReason.EMPTY_TRADE_LIST;
                  int n8 = object2IntOpenHashMap.getOrDefault(autoTraderSkipReason4, 0);
                  object2IntOpenHashMap.put(autoTraderSkipReason4, n8 + 1);
               } else {
                  AutoTraderSkipReason autoTraderSkipReason5 = AutoTraderSkipReason.EMPTY_TRADE_MAP;
                  int n9 = object2IntOpenHashMap.getOrDefault(autoTraderSkipReason5, 0);
                  object2IntOpenHashMap.put(autoTraderSkipReason5, n9 + 1);
               }
            }
         }

         if (villager != null) {
            if ((Boolean)this.rotate.getValue()) {
               RusherHackAPI.getRotationManager().updateRotation(villager2);
               if (!RusherHackAPI.getRotationManager().isLookingAt(villager2)) {
                  return;
               }
            }

            if (this.timer.ticksPassed(this.delay.getValue())) {
               InteractionHelper.interactEntity(villager2, InteractionHand.MAIN_HAND);
               this.lastVillagerId = villager2.getId();
               this.villagerData = villager2.getVillagerData();
               this.timer.reset();
            }
         } else if ((Boolean)this.booleanSetting.getValue()) {
            this.logSkipReasons(object2IntOpenHashMap);
         }
      }

      Screen screen2 = Globals.mc.screen;
      if (Globals.mc.screen instanceof MerchantScreen) {
         MerchantScreen merchantScreen2;
         MerchantMenu merchantMenu = (MerchantMenu)(merchantScreen2 = (MerchantScreen)screen2).getMenu();
         MerchantOffer merchantOffer2 = null;
         Iterator it2 = merchantMenu.getOffers().iterator();

         AutoTrader autoTrader2;
         label147:
         while (true) {
            for (Iterator it3 = it2; it3.hasNext(); it3 = it2) {
               MerchantOffer merchantOffer3;
               if ((merchantOffer3 = (MerchantOffer)it2.next()).isOutOfStock()) {
                  continue label147;
               }

               if (this.canAffordOffer(merchantOffer3, merchantMenu.slots, 3, 39)) {
                  label144:
                  switch ((AutoTraderMode)this.mode.getValue()) {
                     case ALL:
                        merchantOffer = merchantOffer2 = merchantOffer3;
                        break;
                     case WHITELIST:
                        Iterator it4 = this.autoTraderConfig.getItems().iterator();

                        while (it4.hasNext()) {
                           AutoTraderWhitelistEntry autoTraderWhitelistEntry;
                           if ((autoTraderWhitelistEntry = (AutoTraderWhitelistEntry)it4.next()).equals(merchantOffer3)) {
                              merchantOffer = merchantOffer2 = merchantOffer3;
                              int n10 = autoTraderWhitelistEntry.count2();
                              break label144;
                           }
                        }
                     default:
                        merchantOffer = merchantOffer2;
                  }

                  if (merchantOffer != null) {
                     autoTrader2 = this;
                     break label147;
                  }
                  continue label147;
               }
            }

            autoTrader2 = this;
            break;
         }

         if (!autoTrader2.timer.ticksPassed(this.delay.getValue())) {
            return;
         }

         if (merchantOffer2 != null) {
            int n11 = merchantMenu.getOffers().indexOf(merchantOffer2);
            boolean flag2 = true;
            TradeOfferButton[] tradeOfferButtons2;
            int n12 = (tradeOfferButtons2 = ((IMixinMerchantScreen)merchantScreen2).getTradeOfferButtons()).length;

            for (int j = 0; j < n12; j++) {
               TradeOfferButton tradeOfferButton2;
               if ((tradeOfferButton2 = tradeOfferButtons2[j]).isFocused()) {
                  flag2 = false;
               }
            }

            if (((IMixinMerchantScreen)merchantScreen2).getShopItem() != n11 || flag2) {
               ((IMixinMerchantScreen)merchantScreen2).setShopItem(n11);
               merchantMenu.setSelectionHint(((IMixinMerchantScreen)merchantScreen2).getShopItem());
               merchantMenu.tryMoveItems(((IMixinMerchantScreen)merchantScreen2).getShopItem());
               Globals.mc.player.connection.send(new ServerboundSelectTradePacket(((IMixinMerchantScreen)merchantScreen2).getShopItem()));
            }

            if (Globals.mc.player.getInventory().getFreeSlot() != -1) {
               InventoryUtils.clickSlot(2, true);
               autoTrader2 = this;
            } else {
               InventoryUtils.clickSlot(2, false);
               long l2 = 3853134473925259470L ^ l;
               InventoryUtils.clickSlot(-999, false);
               autoTrader2 = this;
            }

            autoTrader2.timer.reset();
            return;
         }

         Merchant merchant;
         if ((merchant = ((IMixinMerchantMenu)merchantMenu).getTrader()) instanceof Villager) {
            Villager villager4 = (Villager)merchant;
            autoTrader2 = this;
            this.villagerCache.put(villager4.getId(), new AutoTraderVillagerCache(System.currentTimeMillis(), villager4.getVillagerData()));
         } else {
            autoTrader2 = this;
            this.cacheLastVillager();
         }

         if ((Boolean)autoTrader2.autoClose.getValue()) {
            Globals.mc.player.closeContainer();
            this.clearVillager();
         }
      }
   }

   @Override
   public void onEnable() {
      this.villagerCache.clear();
      this.clearVillager();
   }

   private void logSkipReasons(Object2IntMap<AutoTraderSkipReason> object2IntMap) {
      if ((Boolean)this.booleanSetting.getValue()) {
         StringJoiner joiner = new StringJoiner(", ");

         for (ObjectIterator it = object2IntMap.object2IntEntrySet().iterator(); it.hasNext(); ) {
            Entry entry = (Entry)it.next();
            joiner.add(StringUtils.toTitleCase(((AutoTraderSkipReason)entry.getKey()).name()) + ": " + entry.getIntValue());
         }

         String str;
         if (!(str = String.valueOf(joiner)).equals(this.lastDebugMessage)) {
            ChatUtils.print(str);
            this.lastDebugMessage = str;
         }
      }
   }

   private void cacheLastVillager() {
      if (this.lastVillagerId >= 0 && this.villagerData != null) {
         this.villagerCache.put(this.lastVillagerId, new AutoTraderVillagerCache(System.currentTimeMillis(), this.villagerData));
      }
   }

   @Subscribe
   private void onScreenBuildButtons(EventScreen$BuildButtons buildButtons) {
      long l = 136410792023960L;
      Screen screen;
      if ((screen = buildButtons.getScreen()) instanceof MerchantScreen) {
         MerchantScreen merchantScreen;
         int n = ((merchantScreen = (MerchantScreen)screen).width - ((IMixinAbstractContainerScreen)merchantScreen).getImageWidth()) / 2;
         int n2 = (merchantScreen.height - ((IMixinAbstractContainerScreen)merchantScreen).getImageHeight()) / 2;
         long l2 = 5881808755583782832L ^ l;
         this.button = Button.builder(
               Component.literal("AutoTrade"),
               a -> {
                  int n3 = -1;
                  TradeOfferButton[] tradeOfferButtons;
                  int n4 = (tradeOfferButtons = ((IMixinMerchantScreen)merchantScreen).getTradeOfferButtons()).length;
                  int n5;
                  int n6 = n5 = 0;

                  while (true) {
                     if (n6 >= n4) {
                        n6 = n3;
                        break;
                     }

                     TradeOfferButton tradeOfferButton;
                     if ((tradeOfferButton = tradeOfferButtons[n5]).isFocused()) {
                        n6 = n3 = tradeOfferButton.getIndex() + ((IMixinMerchantScreen)merchantScreen).getScrollOff();
                        break;
                     }

                     n6 = ++n5;
                  }

                  if (n6 >= 0 && ((MerchantMenu)merchantScreen.getMenu()).getOffers().size() > n3) {
                     MerchantOffer merchantOffer = merchantScreen.getMenu().getOffers().get(n3);
                     ItemStack stack = merchantOffer.getCostA();
                     ItemStack stack2 = merchantOffer.getCostB();
                     ItemStack stack3 = merchantOffer.getResult();
                     AutoTraderWhitelistEntry autoTraderWhitelistEntry = new AutoTraderWhitelistEntry(
                        stack.getItem(), stack.getCount(), stack2.getItem(), stack2.getCount(), stack3.getItem(), extractEnchantLevels(stack3.getEnchantments()), 32767
                     );
                     if (!this.autoTraderConfig.getItems().contains(autoTraderWhitelistEntry)) {
                        this.autoTraderConfig.addEntry(autoTraderWhitelistEntry);
                        NotificationType notificationType = NotificationType.INFO;
                        Object[] args = new Object[]{autoTraderWhitelistEntry, null};
                        args[1] = this.getDisplayName();
                        this.sendNotification(notificationType, String.format("Added %s to %s whitelist", args));
                        return;
                     }

                     this.sendNotification(NotificationType.ERROR, String.format("%s is already on the whitelist!", new Object[]{autoTraderWhitelistEntry}));
                  }
               }
            )
            .size(88, 15)
            .pos(n + 5, n2 + ((IMixinAbstractContainerScreen)merchantScreen).getImageHeight())
            .build();
         this.button.active = false;
         ((IMixinScreen)merchantScreen).invokeAddRenderableWidget(this.button);
      }
   }

   public AutoTrader() {
      super("AutoTrader", "Automatically trades with villagers", ModuleCategory.MISC);
      BooleanSetting setting = new BooleanSetting("Debug", false);
      this.booleanSetting = setting.setHidden(true);
      this.autoTraderConfig = new AutoTraderConfig(this, "whitelist.json");
      this.villagerCache = new Int2ObjectOpenHashMap();
      this.lastDebugMessage = "";
      this.lastVillagerId = -1;
      INSTANCE = this;
      this.autoOpen.addSubSettings(this.range, this.rotate);
      this.registerSettings(this.mode, this.autoOpen, this.autoClose, this.delay, this.booleanSetting);
      RusherHackClient.rusherHackClient.getConfigManager().registerConfig(this.autoTraderConfig, this.autoTraderConfig);
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.villagerCache.clear();
      this.clearVillager();
   }

   private void clearVillager() {
      this.lastVillagerId = -1;
      this.villagerData = null;
   }

   public ModuleCommand createAutoTraderCommand() {
      return new AutoTraderCommand(this, this);
   }

   private boolean canAffordOffer(MerchantOffer merchantOffer, NonNullList<Slot> nonNullList, int n, int n2) {
      int n3 = 0;
      int n4 = 0;

      for (int i = n; i < n2; i++) {
         ItemStack stack;
         if (!(stack = ((Slot)nonNullList.get(i)).getItem()).isEmpty()) {
            if (ItemStack.isSameItemSameComponents(stack, merchantOffer.getCostA())) {
               n3 += stack.getCount();
            }

            if (ItemStack.isSameItemSameComponents(stack, merchantOffer.getCostB())) {
               n4 += stack.getCount();
            }

            if (n3 >= merchantOffer.getCostA().getCount() && (merchantOffer.getCostB().isEmpty() || n4 >= merchantOffer.getCostB().getCount())) {
               return true;
            }
         }
      }

      return false;
   }

   public static Object2IntOpenHashMap<ResourceKey<Enchantment>> extractEnchantLevels(ItemEnchantments itemEnchantments) {
      Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();

      for (Iterator it = itemEnchantments.entrySet().iterator(); it.hasNext(); ) {
         Entry entry = (Entry)it.next();
         object2IntOpenHashMap.put((ResourceKey)((Holder)entry.getKey()).unwrapKey().get(), entry.getIntValue());
      }

      return object2IntOpenHashMap;
   }

   @Override
   public org.rusherhack.client.api.feature.command.ModuleCommand createCommand() { return this.createAutoTraderCommand(); }
}
