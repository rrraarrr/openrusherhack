package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.module.misc.ExtraTooltips;

import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.exceptions.ValidationException;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class PeekCommand extends Command {
   private AbstractContainerScreen<?> pendingScreen;

   @CommandExecutor(subCommand = "shulker")
   private String peekShulkerSub() {
      return this.peekShulker();
   }

   @CommandExecutor(subCommand = {"enderchest", "echest"})
   private String peekEnderChest() {
      if (Globals.mc.level != null && Globals.mc.player != null) {
         NonNullList nonNullList;
         if ((nonNullList = ExtraTooltips.INSTANCE.getCachedEnderChestItems()) == null) {
            return "Unable to find ender chest cache for this server. You have to be using the ExtraTooltips EnderChest setting for this command to work!";
         }

         SimpleContainer simpleContainer = new SimpleContainer(27);

         for (int i = 0; i < nonNullList.size(); ) {
            int n = i;
            simpleContainer.setItem(i++, (ItemStack)nonNullList.get(n));
         }

         ShulkerBoxMenu shulkerBoxMenu = new ShulkerBoxMenu(-1, Globals.mc.player.getInventory(), simpleContainer);
         this.pendingScreen = new ShulkerBoxScreen(shulkerBoxMenu, Globals.mc.player.getInventory(), Component.literal("Shulker Box"));
         RusherHackClient.eventBus.subscribe(this);
         return "Opened this shulker";
      } else {
         throw new ValidationException("You must be in-game to use this command.");
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.pendingScreen != null) {
         Globals.mc.setScreen(this.pendingScreen);
         this.pendingScreen = null;
         RusherHackClient.eventBus.unsubscribe(this);
      }
   }

   public PeekCommand() {
      super("peek", "Peek into a shulker's contents while you are holding it");
      String[] strings = new String[]{"shulkerpeek", null};
      strings[1] = "shulker";
      this.addAliases(strings);
   }

   @CommandExecutor
   private String peekShulker() {
      if (Globals.mc.level != null && Globals.mc.player != null) {
         ItemStack stack;
         Item item;
         if ((item = (stack = Globals.mc.player.getMainHandItem()).getItem()) instanceof BlockItem && ((BlockItem)item).getBlock() instanceof ShulkerBoxBlock) {
            List list = ItemUtils.getContainerItemsFromStack(stack);
            SimpleContainer simpleContainer = new SimpleContainer(27);

            for (int i = 0; i < list.size(); ) {
               int n = i;
               simpleContainer.setItem(i++, (ItemStack)list.get(n));
            }

            ShulkerBoxMenu shulkerBoxMenu = new ShulkerBoxMenu(-1, Globals.mc.player.getInventory(), simpleContainer);
            this.pendingScreen = new ShulkerBoxScreen(shulkerBoxMenu, Globals.mc.player.getInventory(), Component.literal("Shulker Box"));
            RusherHackClient.eventBus.subscribe(this);
            return "Opened this shulker";
         } else {
            return "You are not holding a shulker box";
         }
      } else {
         throw new ValidationException("You must be in-game to use this command.");
      }
   }
}
