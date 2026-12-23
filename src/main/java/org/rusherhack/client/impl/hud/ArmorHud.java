package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.util.enums.ArmorDurabilityMode;
import org.rusherhack.client.impl.util.enums.ArmorHudAxis;
import org.rusherhack.client.impl.module.render.Nametags;

import com.mojang.blaze3d.platform.Window;
import java.util.Iterator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.hud.ResizeableHudElement;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class ArmorHud extends ResizeableHudElement {
   private final BooleanSetting hotbarLock;
   private final EnumSetting<ArmorHudAxis> axis;
   private final BooleanSetting autoAdjust;
   private double textHeight;
   private final EnumSetting<ArmorDurabilityMode> durability = new EnumSetting<>("Durability", ArmorDurabilityMode.OFF);

   @Override
   public void renderContent(RenderContext context, double d, double d2) {
      boolean flag = this.axis.getValue().equals(ArmorHudAxis.X);
      boolean flag2 = !this.durability.getValue().equals(ArmorDurabilityMode.OFF);

      boolean flag3 = (boolean)flag2;
      this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      Matrix3x2fStack pose = context.pose();
      GuiGraphics graphics = context.graphics();
      double d3;
      this.textHeight = d3 = font.getFontHeight();
      if ((Boolean)this.hotbarLock.getValue() && flag) {
         Window window;
         Window window2 = window = Globals.mc.getWindow();
         this.setStartX(window.getGuiScaledWidth() / 2.0 + 11.0);
         this.setStartY(window2.getGuiScaledHeight() - 55 - (flag3 ? d3 + 1.0 : 0.0) - this.getBarOffset());
      }

      pose.pushMatrix();
      byte b = 0;
      Iterator it = PlayerUtils.getArmorStacks().iterator();

      label68:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            ItemStack stack = (ItemStack)it.next();
            byte b2 = flag ? b : 0;
            int n;
            if (!flag) {
               n = b;
            } else if (flag3) {
               n = (int)d3;
               n += 1;
            } else {
               n = 0;
            }

            int n2 = n;
            boolean flag4 = stack.isEmpty();
            b += 19;
            if (flag4) {
               it2 = it;
            } else {
               graphics.renderItem(stack, b2, n2);
               graphics.renderItemDecorations(Globals.mc.font, stack, b2, n2);
               if (flag3) {
                  int n3;
                  if ((n3 = (int)(ItemUtils.getDurability(stack) * 100.0F)) >= 0) {
                     String str = this.durability.getValue().equals(ArmorDurabilityMode.PERCENTAGE)
                        ? String.valueOf(n3)
                        : String.valueOf(stack.getMaxDamage() - stack.getDamageValue());
                     double d4;
                     boolean flag5;
                     if (flag) {
                        d4 = b2 + 8 - font.getStringWidth(str) / 2.0;
                        flag5 = flag;
                     } else {
                        d4 = b2 + 19;
                        flag5 = flag;
                     }

                     double d5;
                     ItemStack stack2;
                     if (flag5) {
                        d5 = n2 - d3 - 1.0;
                        stack2 = stack;
                     } else {
                        d5 = n2 + 3;
                        stack2 = stack;
                     }

                     font.drawString(str, d4, d5, Nametags.getDurabilityColor(stack2));
                  }
                  continue label68;
               }

               it2 = it;
            }
         }

         pose.popMatrix();
         return;
      }
   }

   public ArmorHud() {
      super("Armor");
      this.axis = new EnumSetting<>("Axis", ArmorHudAxis.X);
      this.hotbarLock = new BooleanSetting("HotbarLock", true).setVisibility(() -> this.axis.getValue().equals(ArmorHudAxis.X));
      this.autoAdjust = new BooleanSetting("AutoAdjust", true).setVisibility(() -> this.axis.getValue().equals(ArmorHudAxis.X));
      this.textHeight = 9.0;
      this.setDescription("The armor that the player is currently wearing");
      this.hotbarLock.addSubSettings(new Setting[]{this.autoAdjust});
      this.registerSettings(this.durability, this.axis, this.hotbarLock);
   }

   @Override
   public double getWidth() {
      return this.axis.getValue().equals(ArmorHudAxis.X) ? 76.0 : 19.0 + (!this.durability.getValue().equals(ArmorDurabilityMode.OFF) ? this.textHeight : 0.0);
   }

   @Override
   public double getHeight() {
      return this.axis.getValue().equals(ArmorHudAxis.Y) ? 76.0 : 19.0 + (!this.durability.getValue().equals(ArmorDurabilityMode.OFF) ? this.textHeight : 0.0);
   }

   @Override
   public boolean shouldUpdateAlignment() {
      return false;
   }

   private int getBarOffset() {
      if (!(Boolean)this.autoAdjust.getValue()) {
         return 0;
      }

      byte b = 0;
      if (!Globals.mc.player.isCreative()
         && (
            Globals.mc.player.isEyeInFluid(FluidTags.WATER)
               || Math.min(Globals.mc.player.getAirSupply(), Globals.mc.player.getMaxAirSupply()) < Globals.mc.player.getMaxAirSupply()
         )) {
         b = 10;
      }

      Entity entity;
      if ((entity = Globals.mc.player.getVehicle()) instanceof LivingEntity) {
         LivingEntity living;
         int n = (living = (LivingEntity)entity).showVehicleHealth() ? (int)(living.getMaxHealth() + 0.5F) / 2 : 0;
         if (n > 30) {
            n = 30;
         }

         int n2 = (int)Math.ceil(n / 10.0);
         if (n == 0 && Globals.mc.gameMode.canHurtPlayer()) {
            n2 = 1;
         }

         return b + 10 * n2 - 10;
      } else {
         return Globals.mc.player.isCreative() ? -16 : b;
      }
   }
}
