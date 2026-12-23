package org.rusherhack.client.impl.module.misc;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Options;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.StringUtils;
import org.rusherhack.core.utils.Timer;

public final class SkinBlink extends ToggleableModule {
   private final Map<PlayerModelPart, BooleanSetting> playerModelPartMap;
   private final EnumSetting<SkinBlinkMode> mode = new EnumSetting<>("Mode", SkinBlinkMode.ALL);
   private final NullSetting layers = new NullSetting("Layers");
   private final Timer timer = new Timer();
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 3, 0, 20);

   public SkinBlink() {
      super("SkinBlink", "Flash skin layers on and off", ModuleCategory.MISC);
      this.playerModelPartMap = new HashMap<>();
      PlayerModelPart[] playerModelParts;
      int n = (playerModelParts = PlayerModelPart.values()).length;

      for (int i = 0; i < n; ) {
         PlayerModelPart playerModelPart = playerModelParts[i];
         BooleanSetting setting = new BooleanSetting(StringUtils.toTitleCase(playerModelPart.name()), !playerModelPart.equals(PlayerModelPart.CAPE));
         setting.onChange(a -> {
            Boolean flag = a;
            if (!flag) {
               Globals.mc.options.setModelPart(playerModelPart, true);
            }
         });
         this.layers.addSubSettings(new Setting[]{setting});
         i++;
         this.playerModelPartMap.put(playerModelPart, setting);
      }

      this.registerSettings(this.mode, this.delay, this.layers);
   }

   @Override
   public void onDisable() {
      PlayerModelPart[] playerModelParts;
      int n = (playerModelParts = PlayerModelPart.values()).length;

      for (int i = 0; i < n; ) {
         PlayerModelPart playerModelPart = playerModelParts[i];
         i++;
         Globals.mc.options.setModelPart(playerModelPart, true);
      }
   }

   @Subscribe
   public void onUpdate(EventUpdate event) {
      if (this.timer.ticksPassed(this.delay.getValue())) {
         PlayerModelPart[] playerModelParts;
         int n = (playerModelParts = PlayerModelPart.values()).length;

         for (int i = 0; i < n; i++) {
            PlayerModelPart playerModelPart = playerModelParts[i];
            if ((Boolean)this.playerModelPartMap.get(playerModelPart).getValue() && (this.mode.getValue().equals(SkinBlinkMode.ALL) || Math.random() * 3.0 > 1.0)) {
               Options options = Globals.mc.options;
               boolean flag = !Globals.mc.options.isModelPartEnabled(playerModelPart);

               options.setModelPart(playerModelPart, flag);
            }
         }

         Globals.mc.options.broadcastOptions();
         this.timer.reset();
      }
   }
}
