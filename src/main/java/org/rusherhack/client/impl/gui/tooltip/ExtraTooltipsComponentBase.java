package org.rusherhack.client.impl.gui.tooltip;

import java.util.function.Predicate;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.utils.InputUtils;

public abstract class ExtraTooltipsComponentBase implements ClientTooltipComponent, TooltipComponent {
   private ItemStack itemStack = ItemStack.EMPTY;
   private final Predicate<ItemStack> predicate;

   public abstract void renderTooltipContent(GuiGraphics graphics, Matrix3x2fStack pose, double d, double d2, double d3, double d4);

   public ExtraTooltipsComponentBase(Predicate<ItemStack> predicate2) {
      this.predicate = predicate2;
   }

   public boolean matchesAndSelect(ItemStack stack) {
      if (this.predicate.test(stack)) {
         this.itemStack = stack;
         return true;
      } else {
         return false;
      }
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   @Override
   public void renderImage(Font font, int n, int n2, int n3, int n4, GuiGraphics graphics) {
      Matrix3x2fStack pose = graphics.pose();
      double mouseX = InputUtils.getMouseX();
      double mouseY = InputUtils.getMouseY();
      this.renderTooltipContent(graphics, pose, n, n2, mouseX, mouseY);
   }

   public Predicate<ItemStack> getPredicate() {
      return this.predicate;
   }

   public float getScale() {
      return 1.0F;
   }
}
