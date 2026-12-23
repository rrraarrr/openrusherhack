package org.rusherhack.client.impl.module.render;
import net.minecraft.client.CameraType;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.render.IMixinCamera;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.impl.events.game.EventEntityTurn;
import org.rusherhack.client.impl.events.game.render.EventCameraDistance;
import org.rusherhack.client.impl.events.game.render.EventCameraSetup;
import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.animation.Easing;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.MathUtils;

public final class FreeLook extends ToggleableModule {
   private final EnumSetting<FreeLookCamera> camera = new EnumSetting<>("Camera", FreeLookCamera.THIRD_PERSON);
   private CameraType prevCameraType;
   private final EnumSetting<FreeLookUsage> usage = new EnumSetting<>("Usage", FreeLookUsage.HOLD);
   private final Animation animation;
   private float cameraPitch;
   private float cameraYaw;
   private final BooleanSetting smooth = new BooleanSetting("Smooth", true).setVisibility(() -> this.camera.getValue() == FreeLookCamera.THIRD_PERSON);
   private final BooleanSetting onlyPitch = new BooleanSetting("OnlyPitch", false);
   private boolean turningYawOnly;
   private static final long f = 350L;

   @Subscribe
   private void onUpdate(EventUpdate event) {
      CameraType cameraType;
      if ((cameraType = this.camera.getValue().cameraType) != null) {
         Globals.mc.options.setCameraType(cameraType);
      }

      if (this.usage.getValue().equals(FreeLookUsage.HOLD) && !((IKey)RusherHackClient.rusherHackClient.getBindManager().getBindRegistry().get(this)).isKeyDown()) {
         this.toggle();
      }
   }

   @Override
   public void onEnable() {
      if (Globals.mc.player != null) {
         this.cameraYaw = Globals.mc.player.getYRot();
         this.cameraPitch = Globals.mc.player.getXRot();
         CameraType cameraType;
         if ((cameraType = this.camera.getValue().cameraType) != null) {
            this.prevCameraType = Globals.mc.options.getCameraType();
            if (this.prevCameraType.isFirstPerson()) {
               this.animation.restart().play();
            }

            Globals.mc.options.setCameraType(cameraType);
         }
      }
   }

   @Subscribe
   private void onEntityTurn(EventEntityTurn event) {
      if (!this.turningYawOnly) {
         if (event.getEntity().equals(Globals.mc.player)) {
            event.setCancelled(true);
            double d = event.getXRot();
            double d2 = event.getYRot();
            FreeLook freeLook;
            if (!(Boolean)this.onlyPitch.getValue()) {
               freeLook = this;
               this.cameraYaw = (float)(this.cameraYaw + d2 * 0.15);
            } else {
               this.turningYawOnly = true;
               Globals.mc.player.turn(event.getYRot(), 0.0);
               this.turningYawOnly = false;
               if (Math.abs(d2) / Math.abs(d) > 0.5) {
                  return;
               }

               freeLook = this;
            }

            freeLook.cameraPitch = (float)(this.cameraPitch + d * 0.15);
            this.cameraPitch = MathUtils.clamp(this.cameraPitch, -90.0F, 90.0F);
         }
      }
   }

   @Subscribe
   private void onCameraDistance(EventCameraDistance event) {
      if ((Boolean)this.smooth.getValue()) {
         event.setDistance((float)(this.animation.get() * event.getDistance()));
      }
   }

   @Override
   public void onDisable() {
      if (Globals.mc.player != null && this.prevCameraType != null) {
         Globals.mc.options.setCameraType(this.prevCameraType);
         this.prevCameraType = null;
      }
   }

   @Subscribe
   private void onCameraSetup(EventCameraSetup event) {
      ((IMixinCamera)event.getCamera()).invokeSetRotation(this.cameraYaw, this.cameraPitch);
   }

   public FreeLook() {
      super("FreeLook", "Allows you to look around freely without changing your moving direction", ModuleCategory.RENDER);
      this.prevCameraType = null;
      this.turningYawOnly = false;
      this.animation = new Animation(Easing.EASE_OUT, f).play();
      this.setNotify(false);
      this.setDrawn(true);
      this.registerSettings(this.usage, this.camera, this.smooth, this.onlyPitch);
   }
}
