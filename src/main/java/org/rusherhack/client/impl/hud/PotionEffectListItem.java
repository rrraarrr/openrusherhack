package org.rusherhack.client.impl.hud;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.hud.HudElement$Alignment;
import org.rusherhack.client.api.feature.hud.ListHudElement;
import org.rusherhack.client.api.feature.hud.ListHudElement$ColorMode;
import org.rusherhack.client.api.feature.hud.ListHudElement$ListItem;
import org.rusherhack.client.api.render.RenderContext;

public final class PotionEffectListItem extends ListHudElement$ListItem {
   public final PotionEffectsHud potionEffectsHud;
   MobEffectInstance mobEffectInstance;
   final Holder<MobEffect> effect;

   public PotionEffectListItem(PotionEffectsHud potionEffectsHud2, ListHudElement listHudElement, MobEffectInstance mobEffectInstance2) {
      super(potionEffectsHud2, listHudElement);
      this.potionEffectsHud = potionEffectsHud2;
      this.effect = mobEffectInstance2.getEffect();
      this.mobEffectInstance = mobEffectInstance2;
   }

   @Override
   public boolean shouldRemove() {
      if (Globals.mc.player != null && Globals.mc.player.hasEffect(this.effect)) {
         return false;
      }

      return true;
   }

   @Override
   public void render(RenderContext context, int n) {
      HudElement$Alignment alignment = this.getParent().getAlignment();
      boolean flag = (Boolean)this.potionEffectsHud.icons.getValue() && this.mobEffectInstance.showIcon();

      boolean flag2 = flag;
      if (!flag2
         || !alignment.equals(HudElement$Alignment.BOTTOM_LEFT) && !alignment.equals(HudElement$Alignment.TOP_LEFT) && !alignment.equals(HudElement$Alignment.TOP_CENTER)) {
         flag = false;
      } else {
         flag = true;
      }

      boolean flag3 = flag;
      this.getFontRenderer().drawString(this.getText(), flag3 ? 10.0 : 0.0, 0.0, this.getColor(n));
      if (flag2) {
         GuiGraphics graphics = context.graphics();
         Matrix3x2fStack pose = context.pose();
         Identifier id = Gui.getMobEffectSprite(this.mobEffectInstance.getEffect());
         pose.pushMatrix();
         pose.translate(flag3 ? 0.0F : (float)(this.getWidth() - 10.0), 0.0F);
         pose.scale(0.5F, 0.5F);
         graphics.blitSprite(RenderPipelines.GUI_TEXTURED, id, 0, 0, 18, 18);
         pose.popMatrix();
      }
   }

   @Override
   public double getWidth() {
      return this.getFontRenderer().getStringWidth(this.toString()) + (this.potionEffectsHud.icons.getValue() && this.mobEffectInstance.showIcon() ? 10 : 0);
   }

   @Override
   public Component getText() {
      MutableComponent component = Component.empty().append(PotionEffectsHud.formatEffectName(this.mobEffectInstance));
      if (((ListHudElement$ColorMode)PotionEffectsHud.getColorMode(this.potionEffectsHud).getValue()).equals(ListHudElement$ColorMode.DYNAMIC)) {
         component.withStyle(Style.EMPTY.withColor(this.mobEffectInstance.getEffect().value().getColor()));
      }

      if ((Boolean)this.potionEffectsHud.duration.getValue()) {
         Component component2 = MobEffectUtil.formatDuration(this.mobEffectInstance, 1.0F, Globals.mc.level.tickRateManager().tickrate());
         MutableComponent component3 = Component.empty()
            .append(this.potionEffectsHud.parentheses.getValue() ? "(" : "")
            .append(component2)
            .append(this.potionEffectsHud.parentheses.getValue() ? ")" : "")
            .withStyle(Style.EMPTY.withColor(this.potionEffectsHud.colorSetting.getValueRGB()));
         component.append(CommonComponents.SPACE).append(component3);
      }

      return component;
   }
}
