package org.rusherhack.client.impl.command.arg;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.rusherhack.client.ItemEnchantHelper;
import org.rusherhack.client.api.feature.command.arg.EnchantReference;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class EnchantReferenceArg implements IArg<EnchantReference> {
   public EnchantReference parseEnchantReference(CommandProcessingSink sink, String str) {
      String str2 = str.contains("=") ? str.split("=")[0] : str;
      String str3;
      if (str.contains("=")) {
         String[] strings = str.split("=");
         str3 = strings[1];
      } else {
         str3 = "0";
      }

      String str4 = str3;
      if (ItemEnchantHelper.getEnchantmentRegistry() == null) {
         throw new ArgumentException("Enchantment registry is null");
      }

      ResourceKey key;
      if (ItemEnchantHelper.getEnchantmentHolder(key = ResourceKey.create(Registries.ENCHANTMENT, Identifier.tryParse(str2))).isEmpty()) {
         throw new ArgumentException("Unknown enchantment: " + str2);
      }

      try {
         return new EnchantReference(key, Integer.parseInt(str4));
      } catch (NumberFormatException e) {
         throw new ArgumentException("Invalid level: " + str4);
      }
   }

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      if (ItemEnchantHelper.getEnchantmentRegistry() != null) {
         ItemEnchantHelper.getEnchantmentRegistry().listElementIds().filter(a -> {
            ResourceKey key = a;
            return key.identifier().toString().toLowerCase().contains(str.toLowerCase());
         }).map(a2 -> a2.identifier().toString()).forEach(list::add);
      }

      return list;
   }
   public org.rusherhack.client.api.feature.command.arg.EnchantReference parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseEnchantReference(_a0, _a1); }
}
