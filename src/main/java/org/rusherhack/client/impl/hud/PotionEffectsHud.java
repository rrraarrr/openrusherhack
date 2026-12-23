package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.setting.PotionEffectsColorSetting;
import java.awt.Color;
import java.util.Iterator;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.ListHudElement;
import org.rusherhack.client.api.feature.hud.ListHudElement$ListItem;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class PotionEffectsHud extends ListHudElement {
   public final ColorSetting colorSetting;
   final BooleanSetting duration = new BooleanSetting("Duration", true);
   final BooleanSetting icons = new BooleanSetting("Icons", true);
   final BooleanSetting parentheses = new BooleanSetting("Parentheses", true);

   static MutableComponent formatEffectName(MobEffectInstance mobEffectInstance) {
      MutableComponent component = mobEffectInstance.getEffect().value().getDisplayName().copy();
      int n = mobEffectInstance.getAmplifier();
      if (n >= 1 && mobEffectInstance.getAmplifier() <= 9) {
         MutableComponent component2 = component.append(CommonComponents.SPACE);
         int n2 = mobEffectInstance.getAmplifier();
         component2.append(Component.translatable("enchantment.level." + (n2 + 1)));
      }

      return component;
   }

   public PotionEffectsHud() {
      super("PotionEffects");
      this.colorSetting = new PotionEffectsColorSetting(this, "Color", new Color(255, 255, 255)).setVisibility(() -> {
         if (!RusherHackAPI.getHudManager().isThemeColorSynced()) {
            return true;
         } else {
            return false;
         }
      }).setAlphaAllowed(false);
      this.setDescription("Lists the potion effects currently applied to the player");
      super.colorMode.setVisibility(() -> {
         return true;
      });
      this.duration.addSubSettings(this.parentheses, this.colorSetting);
      this.registerSettings(this.icons, this.duration);
   }

   public static EnumSetting getColorMode(PotionEffectsHud potionEffectsHud) {
      return potionEffectsHud.colorMode;
   }

   @Override
   public void renderContent(RenderContext context, double d, double d2) {
      super.renderContent(context, d, d2);
   }

   @Override
   public void tick() {
      boolean flag = false;
      super.tick();
      Iterator it = Globals.mc.player.getActiveEffects().iterator();

      while (it.hasNext()) {
         MobEffectInstance mobEffectInstance = (MobEffectInstance)it.next();
         boolean flag2 = false;
         Iterator it2 = this.getMembers().iterator();

         while (true) {
            if (!it2.hasNext()) {
               flag = flag2;
               break;
            }

            ListHudElement$ListItem listItem;
            PotionEffectListItem potionEffectListItem;
            if ((listItem = (ListHudElement$ListItem)it2.next()) instanceof PotionEffectListItem && (potionEffectListItem = (PotionEffectListItem)listItem).effect == mobEffectInstance.getEffect()) {
               flag = true;
               potionEffectListItem.mobEffectInstance = mobEffectInstance;
               break;
            }
         }

         if (flag) {
         } else {
            this.add(new PotionEffectListItem(this, this, mobEffectInstance));
         }
      }
   }
}
