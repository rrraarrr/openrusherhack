package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.config.ItemListConfig;
import org.rusherhack.client.impl.gui.component.ExtraChestDropHandler;
import org.rusherhack.client.impl.gui.component.ExtraChestFillHandler;
import org.rusherhack.client.impl.gui.component.ExtraChestStealHandler;
import org.rusherhack.client.impl.util.ItemListEntry;
import org.rusherhack.client.impl.util.enums.ChestFilterMode;
import org.rusherhack.client.impl.util.enums.ExtraChestMode;
import org.rusherhack.client.impl.module.render.Search;

import java.awt.Color;
import java.util.Iterator;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Button.Builder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.gui.IMixinAbstractContainerScreen;
import org.rusherhack.client.api.accessors.gui.IMixinScreen;
import org.rusherhack.client.api.events.client.input.EventMouse$Key;
import org.rusherhack.client.api.events.client.screen.EventScreen$BuildButtons;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.setting.ItemListSetting;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.impl.events.game.EventContainerClose;
import org.rusherhack.client.impl.events.game.render.EventRenderSlot;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.ListSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class ExtraChest extends ToggleableModule {
   private final BooleanSetting buttons = new BooleanSetting("Buttons", "Add Steal/Fill buttons to container guis", true);
   public final ListSetting<Item> fillBlacklist = new ItemListSetting("Fill Blacklist").setVisibility(() -> this.mode.getValue().equals(ExtraChestMode.FILL) && this.stealMode.getValue().equals(ChestFilterMode.BLACKLIST));
   private final BooleanSetting shulkerHighlight = new BooleanSetting("ShulkerHighlight", false);
   public final EnumSetting<ChestFilterMode> stealMode = new EnumSetting<>("StealMode", ChestFilterMode.ALL);
   public final NumberSetting<Integer> fillDelay = new NumberSetting<>("FillDelay", 1, 0, 20).setVisibility(() -> this.mode.getValue().equals(ExtraChestMode.FILL));
   public final EnumSetting<ChestFilterMode> fillMode = new EnumSetting<>("FillMode", ChestFilterMode.WHITELIST);
   public ExtraChestMode extraChestMode;
   public final ListSetting<Item> dropWhitelist = new ItemListSetting("Drop Whitelist").setVisibility(() -> this.mode.getValue().equals(ExtraChestMode.DROP) && this.stealMode.getValue().equals(ChestFilterMode.WHITELIST));
   public final ListSetting<Item> stealBlacklist = new ItemListSetting("Steal Blacklist").setVisibility(() -> this.mode.getValue().equals(ExtraChestMode.STEAL) && this.stealMode.getValue().equals(ChestFilterMode.BLACKLIST));
   public final BooleanSetting filter = new BooleanSetting("Filter", "Filter the items for the steal and fill buttons", false);
   public final EnumSetting<ExtraChestMode> mode = new EnumSetting<>("Mode", ExtraChestMode.OFF);
   private final ExtraChestDropHandler extraChestDropHandler;
   public final NumberSetting<Integer> stealDelay = new NumberSetting<>("StealDelay", 1, 0, 20).setVisibility(() -> this.mode.getValue().equals(ExtraChestMode.STEAL));
   public final EnumSetting<ChestFilterMode> dropMode = new EnumSetting<>("DropMode", ChestFilterMode.ALL);
   private Button fillButton;
   private final ExtraChestStealHandler extraChestStealHandler;
   public final BooleanSetting useConfigs = new BooleanSetting("UseConfigs", "Use the Steal/Fill config to determine which items to use", false);
   private final ExtraChestFillHandler extraChestFillHandler;
   public final ListSetting<Item> dropBlacklist = new ItemListSetting("Drop Blacklist").setVisibility(() -> this.mode.getValue().equals(ExtraChestMode.DROP) && this.stealMode.getValue().equals(ChestFilterMode.BLACKLIST));
   private final BooleanSetting save = new BooleanSetting("Save", "Saves the text in the search prompt", true);
   private Button stealButton;
   public final NumberSetting<Integer> dropDelay = new NumberSetting<>("DropDelay", 1, 0, 20).setVisibility(() -> this.mode.getValue().equals(ExtraChestMode.DROP));
   public final ListSetting<Item> fillWhitelist = new ItemListSetting("Fill Whitelist").setVisibility(() -> this.mode.getValue().equals(ExtraChestMode.FILL) && this.stealMode.getValue().equals(ChestFilterMode.WHITELIST));
   public EditBox editBox;
   public final ListSetting<Item> stealWhitelist = new ItemListSetting("Steal Whitelist").setVisibility(() -> this.mode.getValue().equals(ExtraChestMode.STEAL) && this.stealMode.getValue().equals(ChestFilterMode.WHITELIST));
   private final ColorSetting color = new ColorSetting("Color", Color.CYAN);
   private final ColorSetting color2 = new ColorSetting("Color", Color.RED);
   public final BooleanSetting search = new BooleanSetting("Search", "Adds a search bar to highlight specific items", true);

   public boolean matchesSearch(ItemStack stack) {
      boolean flag = Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock;
      String[] strings = this.editBox.getValue().toLowerCase().split(";");
      String str = stack.getDisplayName().getString().toLowerCase();
      boolean flag2 = false;
      int n = strings.length;
      int n2;
      int n3 = n2 = 0;

      boolean flag3;
      while (true) {
         if (n3 < n) {
            String str2 = strings[n2];
            if (!str.toLowerCase().contains(str2) && !stack.getItem().getDescriptionId().toLowerCase().contains(str2)) {
               n3 = ++n2;
               continue;
            }

            flag3 = flag2 = true;
            break;
         }

         flag3 = flag2;
         break;
      }

      if (!flag3 && flag) {
         Iterator it = ItemUtils.getContainerItemsFromStack(stack).iterator();

         while (it.hasNext()) {
            ItemStack stack2;
            String str3 = (stack2 = (ItemStack)it.next()).getDisplayName().getString().toLowerCase();
            int n4 = strings.length;

            for (int i = 0; i < n4; i++) {
               String str4 = strings[i];
               if (str3.toLowerCase().contains(str4) || stack2.getItem().getDescriptionId().toLowerCase().contains(str4)) {
                  flag2 = true;
                  break;
               }
            }
         }
      }

      return flag2;
   }

   public boolean isSupportedScreen(Screen screen) {
      if (screen == null || screen instanceof RecipeUpdateListener || screen instanceof CreativeModeInventoryScreen || screen instanceof HorseInventoryScreen) {
         return false;
      } else if (screen instanceof CraftingScreen) {
         return false;
      } else {
         return screen instanceof AnvilScreen ? false : screen instanceof AbstractContainerScreen;
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onRenderSlot(EventRenderSlot event) {
      Slot slot;
      if ((slot = event.getSlot()).hasItem()) {
         GuiGraphics graphics = event.getGuiGraphics();
         ItemStack stack;
         boolean flag = Block.byItem((stack = slot.getItem()).getItem()) instanceof ShulkerBoxBlock;
         if ((Boolean)this.search.getValue()
            && this.editBox != null
            && Globals.mc.screen instanceof AbstractContainerScreen
            && !this.editBox.getValue().isBlank()
            && this.matchesSearch(stack)) {
            graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, this.color.getValueRGB());
         } else {
            if ((Boolean)this.shulkerHighlight.getValue() && flag) {
               graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, this.color2.getValueRGB());
            }
         }
      }
   }

   public ExtraChest() {
      super("ExtraChest", "Automatically steal/fill items from containers", ModuleCategory.MISC);
      this.extraChestDropHandler = new ExtraChestDropHandler(this);
      this.extraChestStealHandler = new ExtraChestStealHandler(this);
      this.extraChestFillHandler = new ExtraChestFillHandler(this);
      this.stealButton = null;
      this.fillButton = null;
      this.editBox = null;
      this.extraChestMode = ExtraChestMode.OFF;
      this.buttons.addSubSettings(new Setting[]{this.useConfigs});
      this.search.addSubSettings(this.save, this.filter, this.color);
      this.shulkerHighlight.addSubSettings(new Setting[]{this.color2});
      this.registerSettings(this.buttons, this.mode, this.stealMode, this.fillMode, this.dropMode, this.stealWhitelist, this.stealBlacklist, this.fillWhitelist, this.fillBlacklist, this.dropWhitelist, this.dropBlacklist, this.stealDelay, this.fillDelay, this.dropDelay, this.search, this.shulkerHighlight);
      RusherHackClient.eventBus.subscribe(this.extraChestDropHandler);
      RusherHackClient.eventBus.subscribe(this.extraChestStealHandler);
      RusherHackClient.eventBus.subscribe(this.extraChestFillHandler);
      ItemListConfig itemListConfig = new ItemListConfig("extrachest", "fill_whitelist");
      ItemListConfig itemListConfig2 = new ItemListConfig("extrachest", "fill_blacklist");
      ItemListConfig itemListConfig3 = new ItemListConfig("extrachest", "steal_whitelist");
      ItemListConfig itemListConfig4 = new ItemListConfig("extrachest", "steal_blacklist");
      ItemListConfig itemListConfig5 = new ItemListConfig("extrachest", "drop_whitelist");
      ItemListConfig itemListConfig6 = new ItemListConfig("extrachest", "drop_blacklist");
      if (itemListConfig.getFile().exists()) {
         itemListConfig.read(itemListConfig);
         Iterator it = itemListConfig.getItems().iterator();

         while (it.hasNext()) {
            ItemListEntry itemListEntry = (ItemListEntry)it.next();
            this.fillWhitelist.add(itemListEntry.getItem());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.fillWhitelist);
      }

      if (itemListConfig2.getFile().exists()) {
         itemListConfig2.read(itemListConfig2);
         Iterator it2 = itemListConfig2.getItems().iterator();

         while (it2.hasNext()) {
            ItemListEntry itemListEntry2 = (ItemListEntry)it2.next();
            this.fillBlacklist.add(itemListEntry2.getItem());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.fillBlacklist);
      }

      if (itemListConfig3.getFile().exists()) {
         itemListConfig3.read(itemListConfig3);
         Iterator it3 = itemListConfig3.getItems().iterator();

         while (it3.hasNext()) {
            ItemListEntry itemListEntry3 = (ItemListEntry)it3.next();
            this.stealWhitelist.add(itemListEntry3.getItem());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.stealWhitelist);
      }

      if (itemListConfig4.getFile().exists()) {
         itemListConfig4.read(itemListConfig4);
         Iterator it4 = itemListConfig4.getItems().iterator();

         while (it4.hasNext()) {
            ItemListEntry itemListEntry4 = (ItemListEntry)it4.next();
            this.stealBlacklist.add(itemListEntry4.getItem());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.stealBlacklist);
      }

      if (itemListConfig5.getFile().exists()) {
         itemListConfig5.read(itemListConfig5);
         Iterator it5 = itemListConfig5.getItems().iterator();

         while (it5.hasNext()) {
            ItemListEntry itemListEntry5 = (ItemListEntry)it5.next();
            this.dropWhitelist.add(itemListEntry5.getItem());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.dropWhitelist);
      }

      if (itemListConfig6.getFile().exists()) {
         itemListConfig6.read(itemListConfig6);
         Iterator it6 = itemListConfig6.getItems().iterator();

         while (it6.hasNext()) {
            ItemListEntry itemListEntry6 = (ItemListEntry)it6.next();
            this.dropBlacklist.add(itemListEntry6.getItem());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.dropBlacklist);
      }
   }

   @Subscribe
   private void onMouseKey(EventMouse$Key key) {
      Screen screen = Globals.mc.screen;
      if (Globals.mc.screen instanceof AbstractContainerScreen) {
         int action = key.getAction();
         if (action == 1) {
            if (this.editBox != null && !this.editBox.isHovered()) {
               this.editBox.setFocused(false);
            }

            if (this.fillButton != null && !this.fillButton.isHovered()) {
               this.fillButton.setFocused(false);
            }

            if (this.stealButton != null && !this.stealButton.isHovered()) {
               this.stealButton.setFocused(false);
            }

            return;
         }
      }
   }

   @Subscribe
   private void onScreenBuildButtons(EventScreen$BuildButtons buildButtons) {
      long l = 52376844956249L;
      Screen screen;
      if ((screen = buildButtons.getScreen()) instanceof AbstractContainerScreen) {
         AbstractContainerScreen abstractContainerScreen;
         if (!((abstractContainerScreen = (AbstractContainerScreen)screen) instanceof CreativeModeInventoryScreen)) {
            IMixinAbstractContainerScreen abstractContainerScreen2 = (IMixinAbstractContainerScreen)abstractContainerScreen;
            if ((Boolean)this.search.getValue()) {
               String str = this.editBox != null ? this.editBox.getValue() : "";
               int n = abstractContainerScreen2.getImageWidth();
               byte b = 0;
               this.editBox = new EditBox(
                  Globals.mc.font, abstractContainerScreen.width / 2 - n / 2, abstractContainerScreen.height / 2 - abstractContainerScreen2.getImageHeight() / 2 - 14 + b, n, 12, Component.literal("Search")
               );
               if ((Boolean)this.save.getValue()) {
                  this.editBox.setValue(str);
               }

               ((IMixinScreen)abstractContainerScreen).invokeAddRenderableWidget(this.editBox);
            }

            if ((Boolean)this.buttons.getValue() && this.isSupportedScreen(abstractContainerScreen)) {
               Builder builder = Button.builder(Component.literal("Steal"), a -> this.extraChestMode = ExtraChestMode.STEAL);
               Objects.requireNonNull(Globals.mc.font);
               this.stealButton = builder.size(35, 15).pos(abstractContainerScreen.width / 2 + abstractContainerScreen2.getImageWidth() / 2, abstractContainerScreen.height / 2 - abstractContainerScreen2.getImageHeight() / 2).build();
               long l2 = 3421093576176072898L ^ l;
               builder = Button.builder(Component.literal("Fill"), a2 -> this.extraChestMode = ExtraChestMode.FILL);
               Objects.requireNonNull(Globals.mc.font);
               this.fillButton = builder.size(35, 15)
                  .pos(abstractContainerScreen.width / 2 + abstractContainerScreen2.getImageWidth() / 2, abstractContainerScreen.height / 2 - abstractContainerScreen2.getImageHeight() / 2 + 9 + 7)
                  .build();
               ((IMixinScreen)abstractContainerScreen).invokeAddRenderableWidget(this.stealButton);
               ((IMixinScreen)abstractContainerScreen).invokeAddRenderableWidget(this.fillButton);
            }
         }
      }
   }

   @Subscribe
   private void onContainerClose(EventContainerClose event) {
      Screen screen = Globals.mc.screen;
      if (Globals.mc.screen instanceof AbstractContainerScreen && (Boolean)this.search.getValue()) {
         if (this.editBox != null && this.editBox.isFocused()) {
            event.setCancelled(true);
         }
      }
   }
}
