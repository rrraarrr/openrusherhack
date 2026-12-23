package org.rusherhack.mixin.mixins.common.world.item;

import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MapItemSavedData.class)
public class MixinMapItemSavedData {
   @Inject(method = "getDecorations", at = @At("HEAD"), cancellable = true)
   private void getMapDecorations(CallbackInfoReturnable<Iterable<MapDecoration>> cir) {
      MixinHelper.getMapDecorations(cir);
   }
}
