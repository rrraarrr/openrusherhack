package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinLivingEntity;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class NoJumpDelay extends ToggleableModule {
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 0, 0, 10);

   public NoJumpDelay() {
      super("NoJumpDelay", "Removes the vanilla jump delay when holding jump button", ModuleCategory.MOVEMENT);
      this.registerSettings(new Setting[]{this.delay});
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      IMixinLivingEntity livingEntity;
      if ((livingEntity = (IMixinLivingEntity)Globals.mc.player).getNoJumpDelay() > this.delay.getValue()) {
         livingEntity.setNoJumpDelay(this.delay.getValue());
      }
   }
}
