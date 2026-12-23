package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import java.io.File;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.player.EventInteract;
import org.rusherhack.client.api.events.player.EventInteract$Action;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.graphic.TextureGraphic;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class Hitmarkers extends ToggleableModule {
   private final NumberSetting<Float> volume = new NumberSetting<>("Volume", 1.0F, 0.0F, 1.0F);
   private final NumberSetting<Float> scale = new NumberSetting<>("Scale", 1.0F, 0.5F, 5.0F);
   private final NumberSetting<Integer> time;
   private int displayTicks;
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final BooleanSetting sound = new BooleanSetting("Sound", true);
   private static final File file = new File(RusherHackAPI.getConfigPath().toFile(), "Hitmarkers");
   private TextureGraphic textureGraphic;

   public Hitmarkers() {
      super("Hitmarkers", "Hitmarkers from Call of Duty", ModuleCategory.RENDER);
      Integer n = 15;
      this.time = new NumberSetting<>("Time", n, 1, 20);
      CollapsibleSettingGroup collapsibleSettingGroup2 = new CollapsibleSettingGroup();
      this.collapsibleSettingGroup = collapsibleSettingGroup2.withDefaults(false, true);
      this.textureGraphic = null;
      this.sound.addSubSettings(new Setting[]{this.volume});
      this.registerSettings(this.time, this.scale, this.collapsibleSettingGroup);

      try {
         this.textureGraphic = new TextureGraphic("rusherhack/graphics/misc/hitmarker.png", 32, 32);
      } catch (Throwable e) {
         this.getLogger().error("Failed to load hitmarker graphic");
      }
   }

   @Override
   public void onEnable() {
      this.displayTicks = 0;
   }

   @Subscribe(priority = -420)
   private void onRender2D(EventRender2D event) {
      if (this.textureGraphic != null && this.displayTicks > 0) {
         this.displayTicks--;
         event.getMatrixStack().pushMatrix();
         RusherHackAPI.getRenderer2D().begin(event.getGraphics());
         event.getMatrixStack().scale(this.scale.getValue(), this.scale.getValue());
         double d = (event.getGraphics().guiWidth() / 2.0F - 8.0F * this.scale.getValue()) * (1.0F / this.scale.getValue()) - 0.5;
         double d2 = (event.getGraphics().guiHeight() / 2.0F - 8.0F * this.scale.getValue()) * (1.0F / this.scale.getValue()) - 0.5;
         RusherHackAPI.getRenderer2D().drawGraphicRectangle(this.textureGraphic, d, d2, 16.0, 16.0);
         RusherHackAPI.getRenderer2D().end();
         event.getMatrixStack().popMatrix();
      }
   }

   @Subscribe
   public void onInteract(EventInteract event) {
      if (event.getAction() == EventInteract$Action.ATTACK && this.collapsibleSettingGroup.matches(event.getTargetEntity())) {
         if ((Boolean)this.sound.getValue()) {
         }

         this.displayTicks = this.time.getValue();
      }
   }
}
