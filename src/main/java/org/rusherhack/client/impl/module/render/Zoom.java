package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.impl.events.game.EventHotbarScroll;
import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.animation.Easing;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.MathUtils;

public final class Zoom extends ToggleableModule {
   private final EnumSetting<ZoomUsage> usage = new EnumSetting<>("Usage", ZoomUsage.HOLD);
   private final BooleanSetting reset = new BooleanSetting("Reset", false);
   private final BooleanSetting cinematic = new BooleanSetting("Cinematic", true).onChange(a -> { if (this.isToggled()) { Globals.mc.options.smoothCamera = a; } });
   private final BooleanSetting smooth = new BooleanSetting("Smooth", true);
   private final Animation animation;
   public static Zoom INSTANCE;
   private final BooleanSetting scroll = new BooleanSetting("Scroll", true);
   private final NumberSetting<Float> zoom = new NumberSetting<>("Zoom", 2.0F, 1.0F, 10.0F).incremental(0.5);
   private float previousZoom;
   private boolean previousSmoothCamera;
   private static final long g = 350L;

   public float getZoomFactor() {
      float value = this.zoom.getValue();
      if ((Boolean)this.smooth.getValue() && this.isToggled() && value > 1.0F) {
         return Math.max(value * (float)this.animation.get(), 1.0F);
      } else {
         return this.isToggled() ? value : 1.0F;
      }
   }

   @Override
   public void onEnable() {
      this.animation.restart().play();
      this.previousZoom = this.zoom.getValue();
      this.previousSmoothCamera = Globals.mc.options.smoothCamera;
   }

   @Subscribe
   private void onHotbarScroll(EventHotbarScroll event) {
      if ((Boolean)this.scroll.getValue()) {
         this.zoom
            .setValue(MathUtils.clamp(this.zoom.getValue().floatValue() + event.getScrollDelta() / 2.0, this.zoom.getMinimum().floatValue(), this.zoom.getMaximum().floatValue()));
         event.setCancelled(true);
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      IKey key = (IKey)RusherHackClient.rusherHackClient.getBindManager().getBindRegistry().get(this);
      if (this.usage.getValue().equals(ZoomUsage.HOLD) && !key.isKeyDown()) {
         this.toggle();
      } else {
         if ((Boolean)this.cinematic.getValue()) {
            Globals.mc.options.smoothCamera = true;
         }
      }
   }

   @Override
   public void onDisable() {
      if ((Boolean)this.reset.getValue()) {
         this.zoom.setValue(this.previousZoom);
      }

      if ((Boolean)this.cinematic.getValue()) {
         Globals.mc.options.smoothCamera = this.previousSmoothCamera;
      }
   }

   public Zoom() {
      super("Zoom", "Zooms in", ModuleCategory.RENDER);
      int n = 6;
      this.animation = new Animation(Easing.LINEAR, g);
      this.previousZoom = 2.0F;
      this.setNotify(false);
      this.setDrawn(false);
      Setting[] settings = new Setting[n];
      settings[0] = this.usage;
      settings[1] = this.zoom;
      settings[2] = this.smooth;
      settings[3] = this.reset;
      settings[4] = this.scroll;
      settings[5] = this.cinematic;
      this.registerSettings(settings);
      INSTANCE = this;
   }
}
