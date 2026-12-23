package org.rusherhack.client.impl.gui.tooltip;
import org.rusherhack.client.impl.util.ExtraTooltipsMapCache;
import org.rusherhack.client.impl.module.misc.ExtraTooltips;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import org.joml.Matrix3x2fStack;

public final class ExtraTooltipsMapComponent extends ExtraTooltipsComponentBase {
   public final ExtraTooltips extraTooltips;

   public ExtraTooltipsMapComponent(ExtraTooltips extraTooltips2) {
      super(a -> {
         ItemStack stack = a;
         if ((Boolean)extraTooltips2.maps.getValue() && extraTooltips2.scale.getValue() > 0.0F && stack.getItem() instanceof MapItem) {
            return true;
         } else {
            return false;
         }
      });
      this.extraTooltips = extraTooltips2;
   }

   @Override
   public float getScale() {
      return this.extraTooltips.scale.getValue();
   }

   @Override
   public int getHeight(Font font) {
      int n = (int)(128.0F * this.getScale());
      return n + 1;
   }

   @Override
   public int getWidth(Font font) {
      return (int)(128.0F * this.getScale());
   }

   @Override
   public void renderTooltipContent(GuiGraphics graphics, Matrix3x2fStack pose, double d, double d2, double d3, double d4) {
      ItemStack stack;
      if ((stack = this.getItemStack()).has(DataComponents.CUSTOM_NAME)) {
         this.extraTooltips.hashMap.putIfAbsent(stack.getHoverName().getString(), new ExtraTooltipsMapCache(this.extraTooltips, stack));
      }

      ExtraTooltipsMapCache extraTooltipsMapCache;
      ExtraTooltipsMapCache extraTooltipsMapCache2 = extraTooltipsMapCache = this.extraTooltips.hashMap.getOrDefault(stack.getHoverName().getString(), new ExtraTooltipsMapCache(this.extraTooltips, stack));
      float f = this.getScale();
      pose.pushMatrix();
      pose.translate((float)d, (float)d2);
      pose.scale(f, f);
      graphics.blit(RenderPipelines.GUI_TEXTURED, ExtraTooltips.identifier, 0, 0, 0.0F, 0.0F, 128, 128, 128, 128);
      pose.translate(6.5F, 6.5F);
      pose.scale(0.9F, 0.9F);
      if (extraTooltipsMapCache2 != null) {
         extraTooltipsMapCache.renderPart(graphics, 0.0, 0.0);
      }

      pose.popMatrix();
   }
}
