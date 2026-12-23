package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.plugin.PluginMetadata;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.OpenUrl;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class PluginCommand extends Command {
   private static final Component component = Component.literal(" - ").withStyle(ChatFormatting.DARK_GRAY);

   private Component formatPluginInfo(PluginMetadata pluginMetadata, boolean flag) {
      boolean flag2 = RusherHackClient.rusherHackClient.getPluginManager().getPluginMetadataSet2().contains(pluginMetadata);
      StringBuilder sb = new StringBuilder(pluginMetadata.getName());
      if (!flag && pluginMetadata.getVersion() != null) {
         sb.append(" ").append(pluginMetadata.getVersion());
      }

      MutableComponent component2 = Component.literal(sb.toString());
      if (pluginMetadata.getUrl() != null && !pluginMetadata.getUrl().isBlank()) {
         component2.withStyle(Style.EMPTY.withClickEvent(new OpenUrl(URI.create(pluginMetadata.getUrl()))));
      }

      component2.withStyle(flag2 ? ChatFormatting.RED : ChatFormatting.GREEN);
      if (flag) {
         return component2;
      }

      if (pluginMetadata.getDescription() != null && !pluginMetadata.getDescription().isBlank()) {
         component2.append("\n  Description: " + pluginMetadata.getDescription());
      }

      if (pluginMetadata.getAuthors() != null && pluginMetadata.getAuthors().length > 0) {
         component2.append("\n  Authors: " + String.join(", ", pluginMetadata.getAuthors()));
      }

      return component2;
   }

   public PluginCommand() {
      super("plugin", "Manage rusherhack plugins");
      String[] strings = new String[]{"plugins", null};
      strings[1] = "pl";
      this.addAliases(strings);
   }

   @CommandExecutor
   private Component listPlugins() {
      Collection collection = RusherHackClient.rusherHackClient.getPluginManager().getPluginMetadataSet();
      Collection collection2 = RusherHackClient.rusherHackClient.getPluginManager().getPluginMetadataSet3();
      MutableComponent component2 = Component.literal("\n");
      boolean flag = true;
      if (!collection2.isEmpty()) {
         MutableComponent component3 = Component.literal(String.format("Core Plugins (%d): \n", new Object[]{collection2.size()})).withStyle(ChatFormatting.BLUE);
         component2.append(component3);
         Iterator it = collection2.iterator();

         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            PluginMetadata pluginMetadata = (PluginMetadata)it.next();
            if (!flag) {
               component2.append(", ");
            }

            component2.append(this.formatPluginInfo(pluginMetadata, true));
            flag = false;
         }
      }

      ArrayList list = new ArrayList();

      for (PluginMetadata pluginMetadata2 : (Iterable<PluginMetadata>)collection) {
         if (!collection2.contains(pluginMetadata2)) {
            list.add(pluginMetadata2);
         }
      }

      if (!flag) {
         component2.append("\n");
      }

      component2.append(Component.literal(String.format("Plugins (%d): \n", new Object[]{list.size()})).withStyle(ChatFormatting.AQUA));
      boolean flag2 = true;
      Iterator it3 = list.iterator();

      for (Iterator it4 = it3; it4.hasNext(); it4 = it3) {
         PluginMetadata pluginMetadata3 = (PluginMetadata)it3.next();
         if (!flag2) {
            component2.append(", ");
         }

         component2.append(this.formatPluginInfo(pluginMetadata3, true));
         flag2 = false;
      }

      return component2;
   }

   @CommandExecutor
   @CommandExecutor$Argument("plugin")
   private Component showPluginInfo(String str) {
      Iterator it = RusherHackClient.rusherHackClient.getPluginManager().getPluginMetadataSet().iterator();

      while (it.hasNext()) {
         PluginMetadata pluginMetadata;
         if ((pluginMetadata = (PluginMetadata)it.next()).getName().equalsIgnoreCase(str)) {
            return this.formatPluginInfo(pluginMetadata, false);
         }
      }

      return Component.literal("Plugin not found.");
   }
}