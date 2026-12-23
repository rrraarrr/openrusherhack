package org.rusherhack.client.impl.module.world;
import net.minecraft.world.level.block.state.BlockState;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.impl.events.game.EventBlockUpdate;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class NoGlitchBlocks extends ToggleableModule {
   private final BooleanSetting breakSetting = new BooleanSetting("Break", true);
   private final BooleanSetting place = new BooleanSetting("Place", true);

   @Subscribe
   private void onBlockUpdate(EventBlockUpdate event) {
      BlockState state;
      if ((state = event.getBlockState()).getBlock() != Globals.mc.level.getBlockState(event.getBlockPos()).getBlock()) {
         boolean flag;
         if (!(flag = state.isAir()) || (Boolean)this.breakSetting.getValue()) {
            if (flag || (Boolean)this.place.getValue()) {
               if (event.getN() == 11) {
                  event.setCancelled(true);
               }
            }
         }
      }
   }

   public NoGlitchBlocks() {
      super("NoGlitchBlocks", "Prevents client-side ghost blocks", ModuleCategory.WORLD);
      this.registerSettings(this.place, this.breakSetting);
   }

   @Override
   public boolean isListening() {
      if (super.isListening() && !Globals.mc.isLocalServer() && !Scaffold.INSTANCE.isToggled()) {
         return true;
      } else {
         return false;
      }
   }
}
