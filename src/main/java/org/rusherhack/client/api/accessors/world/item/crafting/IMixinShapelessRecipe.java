package org.rusherhack.client.api.accessors.world.item.crafting;

import java.util.List;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ShapelessRecipe.class)
public interface IMixinShapelessRecipe {
   @Accessor("ingredients")
   List<Ingredient> getIngredients();
}
