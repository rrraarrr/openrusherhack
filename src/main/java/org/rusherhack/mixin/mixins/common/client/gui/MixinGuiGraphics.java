package org.rusherhack.mixin.mixins.common.client.gui;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public class MixinGuiGraphics {
   @Inject(method = "renderTooltip", at = @At("HEAD"), cancellable = true)
   private void preRenderTooltip(
      Font font, List<ClientTooltipComponent> list, int n, int n2, ClientTooltipPositioner clientTooltipPositioner, @Nullable Identifier id, CallbackInfo ci
   ) {
      MixinHelper.onRenderTooltip(GuiGraphics.class.cast(this), list, n, n2, clientTooltipPositioner, -1, ci);
   }

   @Inject(method = "renderTooltip", at = @At("TAIL"), cancellable = true)
   private void postRenderTooltip(
      Font font, List<ClientTooltipComponent> list, int n, int n2, ClientTooltipPositioner clientTooltipPositioner, @Nullable Identifier id, CallbackInfo ci
   ) {
      MixinHelper.onRenderTooltip(GuiGraphics.class.cast(this), list, n, n2, clientTooltipPositioner, 1, ci);
   }
}
