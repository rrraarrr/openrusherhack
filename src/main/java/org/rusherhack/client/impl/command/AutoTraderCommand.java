package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.util.AutoTraderWhitelistEntry;
import org.rusherhack.client.impl.module.misc.AutoTrader;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Iterator;
import java.util.Optional;
import java.util.StringJoiner;
import net.minecraft.ChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.command.arg.EnchantReference;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class AutoTraderCommand extends ModuleCommand {
   public final AutoTrader autoTrader;

   public AutoTraderCommand(AutoTrader autoTrader2, IModule module) {
      super(module);
      this.autoTrader = autoTrader2;
   }

   @CommandExecutor(subCommand = "trades list")
   public String listTrades() {
      StringJoiner joiner;
      (joiner = new StringJoiner("\n " + ChatFormatting.GREEN)).add("");
      Iterator it = this.autoTrader.autoTraderConfig.getItems().iterator();

      for (Iterator it2 = it; it2.hasNext(); it2 = it) {
         AutoTraderWhitelistEntry autoTraderWhitelistEntry = (AutoTraderWhitelistEntry)it.next();
         joiner.add(this.autoTrader.autoTraderConfig.getItems().indexOf(autoTraderWhitelistEntry) + ". " + autoTraderWhitelistEntry.toString());
      }

      Object[] args = new Object[]{AutoTrader.INSTANCE.getDisplayName(), null, null};
      args[1] = this.autoTrader.autoTraderConfig.getItems().size();
      args[2] = joiner;
      return String.format("%s whitelist {%s}:%s", args);
   }

   @CommandExecutor(subCommand = {"trades remove", "trades rm", "trades del", "trades delete"})
   @CommandExecutor$Argument("index")
   public String removeTrade(int n) {
      long l = 134272768966174L;
      AutoTraderWhitelistEntry autoTraderWhitelistEntry;
      if (n >= 0 && n < this.autoTrader.autoTraderConfig.getItems().size() && (autoTraderWhitelistEntry = (AutoTraderWhitelistEntry)this.autoTrader.autoTraderConfig.getItems().remove(n)) != null) {
         this.autoTrader.autoTraderConfig.removeEntry(autoTraderWhitelistEntry);
         long l2 = 5545487715316389362L ^ l;
         Object[] args = new Object[]{autoTraderWhitelistEntry, null};
         args[1] = AutoTrader.INSTANCE.getDisplayName();
         return String.format("Removed %s from %s whitelist", args);
      } else {
         return "Invalid trade index";
      }
   }

   @CommandExecutor(subCommand = "trades clear")
   public String clearTrades() {
      this.autoTrader.autoTraderConfig.clearEntries();
      return String.format("Cleared %s whitelist", new Object[]{AutoTrader.INSTANCE.getDisplayName()});
   }

   @CommandExecutor(subCommand = "trades add")
   @CommandExecutor$Argument({"firstToSell", "firstToSellMaxPrice", "secondToSell", "secondToSellMaxPrice", "toBuy", "toBuyEnchants"})
   public String addTrade(Item item, Optional<Integer> opt, Optional<Item> opt2, Optional<Integer> opt3, Optional<Item> opt4, Optional<EnchantReference> opt5) {
      long l = 31143010041284L;
      Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
      if (opt5.isPresent()) {
         EnchantReference enchantReference = (EnchantReference)opt5.get();

         for (int i = 0; i < enchantReference.enchantments().length; ) {
            object2IntOpenHashMap.put(enchantReference.enchantments()[i], enchantReference.levels()[i++]);
         }
      }

      int n = opt.orElse(64);
      n = Mth.clamp(n, 1, 64);
      Item item2 = opt2.orElse(Items.AIR);
      int n2 = opt3.orElse(64);
      AutoTraderWhitelistEntry autoTraderWhitelistEntry = new AutoTraderWhitelistEntry(item, n, item2, Mth.clamp(n2, 1, 64), opt4.orElse(Items.AIR), object2IntOpenHashMap, 32767);
      if (this.autoTrader.autoTraderConfig.getItems().contains(autoTraderWhitelistEntry)) {
         return "This trade is already on the whitelist";
      }

      this.autoTrader.autoTraderConfig.addEntry(autoTraderWhitelistEntry);
      long l2 = 3007766251476790345L ^ l;
      Object[] args = new Object[]{autoTraderWhitelistEntry, null};
      args[1] = AutoTrader.INSTANCE.getDisplayName();
      return String.format("Added %s to %s whitelist", args);
   }
}
