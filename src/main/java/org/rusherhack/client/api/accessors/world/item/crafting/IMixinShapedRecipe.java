package org.rusherhack.client.api.accessors.world.item.crafting;

import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ShapedRecipe.class)
public interface IMixinShapedRecipe {
   @Accessor("pattern")
   ShapedRecipePattern getPattern();
}
