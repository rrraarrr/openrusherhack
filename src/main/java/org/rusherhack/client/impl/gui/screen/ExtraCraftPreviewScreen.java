package org.rusherhack.client.impl.gui.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Tuple;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.client.api.Globals;

public final class ExtraCraftPreviewScreen extends AbstractContainerScreen<CraftingMenu> {
   private static final Identifier identifier = Identifier.withDefaultNamespace("textures/gui/container/crafting_table.png");

   public ExtraCraftPreviewScreen(Tuple<NonNullList<ItemStack>, ItemStack> tuple) {
      super(new CraftingMenu(100, Globals.mc.player.getInventory(), ContainerLevelAccess.NULL), Globals.mc.player.getInventory(), Component.literal("Recipe"));
      int n = 0;


      for (int i = 0; n < ((NonNullList)tuple.getA()).size(); n = i) {
         CraftingMenu craftingMenu = (CraftingMenu)super.menu;
         craftingMenu.getSlot(i + 1).set((ItemStack)((NonNullList)tuple.getA()).get(i++));
      }

      this.menu.getSlot(0).set((ItemStack)tuple.getB());
   }

   @Override
   public void renderBg(GuiGraphics graphics, float f, int n, int n2) {
      int n3 = this.leftPos;
      int n4 = (this.height - super.imageHeight) / 2;
      graphics.blit(RenderPipelines.GUI_TEXTURED, identifier, n3, n4, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
   }

   @Override
   public void slotClicked(Slot slot, int n, int n2, ClickType clickType) {
   }
}
