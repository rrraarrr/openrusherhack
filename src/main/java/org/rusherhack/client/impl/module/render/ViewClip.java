package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.impl.events.game.render.EventCameraDistance;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class ViewClip extends ToggleableModule {
   public final NumberSetting<Double> distance = new NumberSetting<>("Distance", 4.0, 1.0, 20.0).incremental(0.1);

   public ViewClip() {
      super("ViewClip", "Ignores block collision for the camera in third person", ModuleCategory.RENDER);
      this.registerSettings(new Setting[]{this.distance});
   }

   @Override
   public String getMetadata() {
      return String.valueOf(this.distance.getValue());
   }

   @Subscribe(priority = 999)
   private void onCameraDistance(EventCameraDistance event) {
      double value = this.distance.getValue();
      event.setDistance((float)value);
   }
}
