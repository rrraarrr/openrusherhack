package org.rusherhack.client.api.accessors.render;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.client.resources.MapTextureManager.MapInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MapTextureManager.class)
public interface IMixinMapTextureManager {
   @Accessor("maps")
   Int2ObjectMap<MapInstance> getMaps();
}
