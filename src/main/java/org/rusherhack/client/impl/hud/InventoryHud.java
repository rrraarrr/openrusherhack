package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.util.enums.InventoryHudMode;
import org.rusherhack.client.impl.module.misc.ExtraTooltips;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.Color;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.hud.ResizeableHudElement;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.BufferUtils;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class InventoryHud extends ResizeableHudElement {
   private final ColorSetting color;
   private final EnumSetting<InventoryHudMode> texture = new EnumSetting<>("Texture", InventoryHudMode.OFF);
   public static Identifier identifier = null;

   @Override
   public void renderContent(RenderContext context, double d, double d2) {
      Matrix3x2fStack pose = context.pose();
      GuiGraphics graphics = context.graphics();
      IFontRenderer font = this.getFontRenderer();
      pose.pushMatrix();
      pose.translate(0.0F, 0.0F);
      this.renderBackground(context, 0.0F, 0.0F, this.color.getValue().getRGB());
      int n = 0;

      for (int i = n; i < 27; i = ++n) {
         ItemStack stack;
         if (!(stack = Globals.mc.player.getInventory().getItem(n + 9)).isEmpty()) {
            byte b;
            int n2;
            if (this.texture.getValue().equals(InventoryHudMode.FULL)) {
               b = 8;
               n2 = n;
            } else {
               b = 1;
               n2 = n;
            }

            int n3 = b + n2 % 9 * 18;
            if (this.texture.getValue().equals(InventoryHudMode.FULL)) {
               b = 7;
               n2 = n;
            } else {
               b = 2;
               n2 = n;
            }

            int n4 = b + n2 / 9 * 18;
            graphics.renderItem(stack, n3, n4);
            graphics.renderItemDecorations(Globals.mc.font, stack, n3, n4);
            if (Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock) {
               ExtraTooltips.INSTANCE.renderShulkerSummary(stack, graphics, n3, n4);
            }
         }
      }

      pose.popMatrix();
   }

   private void renderBackground(RenderContext context, float f, float f2, int n) {
      if (identifier != null) {
         GuiGraphics graphics = context.graphics();
         switch ((InventoryHudMode)this.texture.getValue()) {
            case FULL:
               graphics.blit(RenderPipelines.GUI_TEXTURED, identifier, (int)f, (int)f2, 176.0F, 66.0F, 0, 0, 176, 66, 176, 66, n);
               return;
            case CUT:
               graphics.blit(RenderPipelines.GUI_TEXTURED, identifier, (int)f, (int)f2, 162.0F, 55.0F, 7, 5, 162, 55, 176, 66, n);
         }
      }
   }

   public InventoryHud() {
      super("Inventory");
      this.color = new ColorSetting("Color", Color.WHITE).setVisibility(() -> {
         if (!this.texture.getValue().equals(InventoryHudMode.OFF)) {
            return true;
         } else {
            return false;
         }
      });
      this.setDescription("Shows all items in the player's inventory");
      this.registerSettings(this.texture, this.color);
   }

   @Override
   public double getHeight() {
      return this.texture.getValue().equals(InventoryHudMode.FULL) ? 76.0 : 54.0;
   }

   static {
      try (NativeImage image = NativeImage.read(BufferUtils.resourceToByteBuffer(InventoryHud.class.getClassLoader(), "rusherhack/graphics/misc/27container.png"))) {
         DynamicTexture dynamicTexture = new DynamicTexture(() -> "rusherhack_inventory_texture", image);
         identifier = Identifier.fromNamespaceAndPath("rusherhack", "rusherhack_inventory_texture");
         Globals.mc.getTextureManager().register(identifier, dynamicTexture);
      } catch (Exception e) {
         identifier = null;
      }
   }

   @Override
   public double getWidth() {
      return this.texture.getValue().equals(InventoryHudMode.FULL) ? 176.0 : 162.0;
   }
}
