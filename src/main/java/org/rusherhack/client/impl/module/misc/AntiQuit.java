package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.util.switchmap.AntiQuitSwitchMap;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.gui.IMixinPauseScreen;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class AntiQuit extends ToggleableModule {
   private boolean confirmed;
   private final BooleanSetting disconnect = new BooleanSetting("Disconnect", true);
   private final BooleanSetting gameClose = new BooleanSetting("GameClose", true);

   public AntiQuit() {
      super("AntiQuit", "Prevents accidental disconnects and game closes", ModuleCategory.MISC);
      this.registerSettings(this.disconnect, this.gameClose);
   }

   @Subscribe(stage = Stage.PRE)
   private void onQuit(EventQuit event) {
      AntiQuit antiQuit = this;
      if (!antiQuit.confirmed) {
         switch (AntiQuitSwitchMap.ints[event.getReason().ordinal()]) {
            case 1:
               if (!(Boolean)antiQuit.disconnect.getValue()) {
                  return;
               }

               event.setCancelled(true);
               PauseScreen pauseScreen = (PauseScreen)Globals.mc.screen;
               Globals.mc.setScreen(new ConfirmScreen(a -> {
                  if (a) {
                     this.confirmed = true;
                     ((IMixinPauseScreen)pauseScreen).disconnect();
                     this.confirmed = false;
                  } else {
                     Globals.mc.setScreen(pauseScreen);
                  }
               }, Component.literal("[rusherhack] AntiQuit"), Component.literal("Are you sure you want to disconnect?")));
               return;
            case 2:
               if (!(Boolean)antiQuit.gameClose.getValue()) {
                  return;
               } else {
                  event.setCancelled(true);
                  Screen screen = Globals.mc.screen;
                  Globals.mc.setScreen(new ConfirmScreen(a2 -> {
                     if (a2) {
                        this.confirmed = true;
                        Globals.mc.close();
                        this.confirmed = false;
                     } else {
                        Globals.mc.setScreen(screen);
                     }
                  }, Component.literal("[rusherhack] AntiQuit"), Component.literal("Are you sure you want to quit the game?")));
               }
         }
      }
   }
}
