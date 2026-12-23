package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.gui.component.ChamsTargetGroup;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import java.awt.Color;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.Entity;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.render.EventRenderEntity;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.system.Colors$ColorMode;
import org.rusherhack.client.impl.render.ItemSubmitNodeCollector;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class Chams extends ToggleableModule {
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final BooleanSetting glint = new BooleanSetting("Glint", true).setVisibility(() -> this.mode.getValue().equals(ChamsMode.NORMAL));
   private final EnumSetting<ChamsMode> mode = new EnumSetting<>("Mode", ChamsMode.FILL);
   private final ColorSetting colorSetting;
   private final NullSetting fillSettings = new NullSetting("Fill Settings").setVisibility(() -> this.mode.getValue().equals(ChamsMode.FILL));
   public static Chams INSTANCE;
   private final NumberSetting<Integer> alpha = new NumberSetting<>("Alpha", 50, 0, 255);
   private final EnumSetting<ChamsColorMode> colorMode = new EnumSetting<>("ColorMode", ChamsColorMode.STATIC);

   private boolean shouldApplyChams(Entity entity) {
      if (entity != null && this.collapsibleSettingGroup.matches(entity)) {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe(stage = Stage.ON)
   private void onRenderEntity(EventRenderEntity event) {
      Entity entity = event.getEntity();
      if (this.shouldApplyChams(entity)) {
         event.setNodeCollector(this.wrapNodeCollector(entity, event.getNodeCollector()));
      }
   }

   public Chams() {
      super("Chams", "Change the way models are rendered", ModuleCategory.RENDER);
      ColorSetting colorSetting2 = new ColorSetting("Color", Color.CYAN).setVisibility(() -> this.colorMode.getValue().equals(ChamsColorMode.CUSTOM)).setAlphaAllowed(false);
      this.colorSetting = colorSetting2.setThemeSync(true);
      ChamsTargetGroup chamsTargetGroup = new ChamsTargetGroup(this, "Entities", "Configure the entity types");
      CollapsibleSettingGroup collapsibleSettingGroup2 = chamsTargetGroup.withDefaults(false, true).enableSelf();
      this.collapsibleSettingGroup = collapsibleSettingGroup2.withEndCrystals(true);
      INSTANCE = this;
      this.fillSettings.addSubSettings(this.colorMode, this.colorSetting, this.alpha);
      this.registerSettings(this.mode, this.glint, this.fillSettings, this.collapsibleSettingGroup);
   }

   private SubmitNodeCollector wrapNodeCollector(Entity entity, SubmitNodeCollector submitNodeCollector) {
      if (this.mode.getValue().equals(ChamsMode.NORMAL)) {
         return new ItemSubmitNodeCollector(submitNodeCollector, false, -1, (Boolean)this.glint.getValue());
      }

      Color color = this.colorMode.getValue().equals(ChamsColorMode.STATIC) ? RusherHackAPI.colors().getEntityColor(entity, Colors$ColorMode.STATIC) : this.colorSetting.getValue();
      return new ItemSubmitNodeCollector(submitNodeCollector, true, ColorUtils.transparency(color, this.alpha.getValue()).getRGB(), false);
   }
}
