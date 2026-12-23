package org.rusherhack.client.impl.module.movement;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.impl.events.game.EventBlockSpeedFactor;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class IceSpeed extends ToggleableModule {
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 1.5F, 1.0F, 2.0F);

   @Subscribe
   private void onBlockSpeedFactor(EventBlockSpeedFactor event) {
      boolean flag = !(!(event.getBlock() instanceof IceBlock) && !event.getBlock().equals(Blocks.PACKED_ICE) && !event.getBlock().equals(Blocks.BLUE_ICE));

      if (flag) {
         event.setSpeedFactor(this.speed.getValue());
      }
   }

   public IceSpeed() {
      super("IceSpeed", "Go fast on ice", ModuleCategory.MOVEMENT);
      this.registerSettings(new Setting[]{this.speed});
   }
}
