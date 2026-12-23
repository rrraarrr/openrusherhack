package org.rusherhack.client.impl.command;
import org.rusherhack.client.impl.gui.screen.ExtraCraftPreviewScreen;
import org.rusherhack.client.impl.module.misc.ExtraCraft;

import net.minecraft.util.Tuple;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class ExtraCraftCommand extends ModuleCommand {
   private ExtraCraftPreviewScreen extraCraftPreviewScreen;
   public final ExtraCraft extraCraft;

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.extraCraftPreviewScreen != null) {
         Globals.mc.setScreen(this.extraCraftPreviewScreen);
         this.extraCraftPreviewScreen = null;
         RusherHackClient.eventBus.unsubscribe(this);
      }
   }

   public ExtraCraftCommand(ExtraCraft extraCraft2, IModule module) {
      super(module);
      this.extraCraft = extraCraft2;
      this.extraCraftPreviewScreen = null;
      this.addAliases(new String[]{"recipe"});
   }

   @CommandExecutor(subCommand = "get")
   @CommandExecutor$Argument("recipe name")
   private String getRecipe(String str) {
      RecipeHolder recipeHolder;
      if ((recipeHolder = this.extraCraft.recipes.get(str)) == null) {
         return "Recipe not found";
      }

      Tuple tuple = ExtraCraft.extractRecipeLayout(recipeHolder.value(), 3, 3);
      this.extraCraftPreviewScreen = new ExtraCraftPreviewScreen(tuple);
      RusherHackClient.eventBus.subscribe(this);
      return "Opened recipe";
   }
}
