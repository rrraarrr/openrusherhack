package org.rusherhack.client.impl.module.render;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class FullBright extends ToggleableModule {
   public final BooleanSetting nightVision = new BooleanSetting("NightVision", "Uses the night vision potion effect. Useful if using a shader pack", false)
      .onChange(a -> {
         if (!a && Globals.mc.player != null) {
            Globals.mc.levelRenderer.allChanged();
            Entity[] entitys = new Entity[]{Globals.mc.getCameraEntity(), null};
            entitys[1] = Globals.mc.player;
            this.removeNightVision(entitys);
         }
      });
   public static FullBright fullBright = null;

   public FullBright() {
      super("FullBright", "Makes the world bright", ModuleCategory.RENDER);
      (fullBright = this).registerSettings(new Setting[]{this.nightVision});
   }

   @Override
   public void onEnable() {
      if (Globals.mc.player != null) {
         Globals.mc.levelRenderer.allChanged();
      }
   }

   private void applyNightVision(LivingEntity living) {
      if (!living.hasEffect(MobEffects.NIGHT_VISION)) {
         living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 255));
      }
   }

   private void removeNightVision(Entity... entitys) {
      int n = entitys.length;

      for (int i = 0; i < n; i++) {
         Entity entity;
         LivingEntity living;
         if ((entity = entitys[i]) instanceof LivingEntity
            && (living = (LivingEntity)entity).hasEffect(MobEffects.NIGHT_VISION)
            && living.getEffect(MobEffects.NIGHT_VISION).getAmplifier() == 255) {
            living.removeEffect(MobEffects.NIGHT_VISION);
         }
      }
   }

   @Override
   public void onDisable() {
      if (Globals.mc.player != null) {
         Globals.mc.levelRenderer.allChanged();
         Entity[] entitys = new Entity[]{Globals.mc.getCameraEntity(), null};
         entitys[1] = Globals.mc.player;
         this.removeNightVision(entitys);
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if ((Boolean)this.nightVision.getValue()) {
         Entity entity;
         if ((entity = Globals.mc.getCameraEntity()) instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)entity;
            this.applyNightVision(living);
            if (!living.equals(Globals.mc.player)) {
               this.applyNightVision(Globals.mc.player);
            }
         }
      }
   }
}
