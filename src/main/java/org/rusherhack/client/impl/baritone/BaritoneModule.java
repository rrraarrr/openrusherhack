package org.rusherhack.client.impl.baritone;
import org.rusherhack.client.impl.manager.ServerState;

import baritone.api.BaritoneAPI;
import java.util.Iterator;
import org.rusherhack.client.api.events.internal.EventBaritoneControl;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class BaritoneModule extends Module {
   private final BooleanSetting lagStop;
   private final NullSetting baritoneSettings;
   private final NumberSetting<Float> time;
   private final BindSetting pauseBind;

   public ModuleCommand getNull() {
      return null;
   }

   @Subscribe
   private void onBaritoneControl(EventBaritoneControl event) {
      if (((IKey)this.pauseBind.getValue()).isKeyDown()) {
         event.setCancelled(true);
      } else {
         if ((Boolean)this.lagStop.getValue() && (float)(System.currentTimeMillis() - ServerState.serverState.getLastUpdate()) > this.time.getValue() * 1000.0F) {
            event.setCancelled(true);
         }
      }
   }

   public BaritoneModule() {
      super("Baritone", "Control Baritone settings", ModuleCategory.CLIENT);
      Setting[] settings = new Setting[0];
      this.lagStop = new BooleanSetting("LagStop", "Pause baritone while the server's lagging", true);
      this.time = new NumberSetting<>("Time", 3.0F, 1.0F, 10.0F);
      this.pauseBind = new BindSetting("PauseBind", "Custom key that pauses baritone while held", NullKey.INSTANCE);
      this.baritoneSettings = new NullSetting("BaritoneSettings");
      this.lagStop.addSubSettings(new Setting[]{this.time});
      this.registerSettings(this.lagStop, this.pauseBind, this.baritoneSettings);
      Iterator it = BaritoneAPI.getSettings().allSettings.iterator();

      while (it.hasNext()) {
         baritone.api.Settings.Setting setting = (baritone.api.Settings.Setting)it.next();

         try {
            String name = setting.getName();
            String str = name.substring(0, 1).toUpperCase();
            String name2 = setting.getName();
            String str2 = str + name2.substring(1);
            baritone.api.Settings.Setting setting2 = setting;
            if (settings != null) {
               if (setting.getValueClass() != Boolean.class) {
                  continue;
               }

               setting2 = setting;
            }

            baritone.api.Settings.Setting setting3 = setting2;
            BaritoneBooleanSetting baritoneBooleanSetting = new BaritoneBooleanSetting(this, str2, (Boolean)setting3.value, setting3);
            baritoneBooleanSetting.setShouldSerialize(false);
            this.baritoneSettings.addSubSettings(new Setting[]{baritoneBooleanSetting});
         } catch (Exception e) {
            if (settings == null) {
               break;
            }
         }
      }
   }

   @Override
   public org.rusherhack.client.api.feature.command.ModuleCommand createCommand() { return this.getNull(); }
}
