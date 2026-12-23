package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.module.misc.ExtraCraft;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

public final class ExtraCraftRecipeOutput implements RecipeOutput {
   public final ExtraCraft extraCraft;

   public ExtraCraftRecipeOutput(ExtraCraft extraCraft2) {
      this.extraCraft = extraCraft2;
   }

   @Override
   public void accept(ResourceKey<Recipe<?>> key, Recipe<?> recipe, @Nullable AdvancementHolder advancementHolder) {
      if (recipe instanceof CraftingRecipe) {
         this.extraCraft.recipes.put(key.identifier().getPath(), new RecipeHolder(key, recipe));
      }
   }

   @Override
   public Builder advancement() {
      return Builder.advancement();
   }

   @Override
   public void includeRootAdvancement() {
   }
}
