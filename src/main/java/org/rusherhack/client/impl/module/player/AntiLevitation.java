package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.util.enums.AntiLevitationMode;
import net.minecraft.world.effect.MobEffects;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class AntiLevitation extends ToggleableModule {
   private final EnumSetting<AntiLevitationMode> mode = new EnumSetting<>("Mode", "Action taken when levitation is active", AntiLevitationMode.REMOVE);

   public AntiLevitation() {
      super("AntiLevitation", "Removes the levitation effect", ModuleCategory.PLAYER);
      this.registerSettings(new Setting[]{this.mode});
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (Globals.mc.player.hasEffect(MobEffects.LEVITATION)) {
         switch ((AntiLevitationMode)this.mode.getValue()) {
            case REMOVE:
               Globals.mc.player.removeEffect(MobEffects.LEVITATION);
               return;
            case FLY:
               Globals.mc.player.getAbilities().flying = false;
               double d = 0.0;
               if (Globals.mc.options.keyJump.isDown() && !Globals.mc.options.keyShift.isDown()) {
                  d = 0.1;
               } else if (Globals.mc.options.keyShift.isDown() && !Globals.mc.options.keyJump.isDown()) {
                  d = -0.15;
               }

               Globals.mc.player.setDeltaMovement(Globals.mc.player.getDeltaMovement().x, d, Globals.mc.player.getDeltaMovement().z);
         }
      }
   }
}
