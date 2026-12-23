package org.rusherhack.client.impl.module.misc;
import net.minecraft.util.Mth;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class AntiAim extends ToggleableModule {
   private float yawValue;
   private final NumberSetting<Float> customYaw = new NumberSetting<>("CustomYaw", 180.0F, 0.0F, 360.0F).setVisibility(() -> this.yaw.getValue() == AntiAimYaw.CUSTOM);
   private final BooleanSetting booleanSetting = new BooleanSetting("2b2t", true).setVisibility(() -> this.pitch.getValue() != AntiAimPitch.OFF);
   private final NumberSetting<Float> customPitch = new NumberSetting<>("CustomPitch", -90.0F, 0.0F, 90.0F).setVisibility(() -> this.pitch.getValue() == AntiAimPitch.CUSTOM);
   private final EnumSetting<AntiAimYaw> yaw = new EnumSetting<>("Yaw", AntiAimYaw.JITTER);
   private float pitchValue;
   private final NumberSetting<Float> spinSpeed = new NumberSetting<>("SpinSpeed", 5.0F, -30.0F, 30.0F).setVisibility(() -> this.yaw.getValue() == AntiAimYaw.SPIN);
   private final EnumSetting<AntiAimPitch> pitch = new EnumSetting<>("Pitch", AntiAimPitch.DOWN);

   @Subscribe(priority = 50)
   public void onUpdate(EventUpdate event) {
      if (!Globals.mc.options.keyAttack.isDown() && !Globals.mc.options.keyUse.isDown()) {
         if (this.yaw.getValue() != AntiAimYaw.OFF || this.pitch.getValue() != AntiAimPitch.OFF) {
            this.yawValue = switch ((AntiAimYaw)this.yaw.getValue()) {
               case REVERSE -> Globals.mc.player.getYRot() + 180.0F;
               case CUSTOM -> this.customYaw.getValue();
               case SPIN -> this.yawValue + this.spinSpeed.getValue();
               case JITTER -> this.yawValue + 180.0F;
               case SIDEWAYS -> Globals.mc.player.getYRot() - 90.0F;
               case OFF -> Globals.mc.player.getYRot();
            };

            this.pitchValue = switch ((AntiAimPitch)this.pitch.getValue()) {
               case CUSTOM -> this.customPitch.getValue();
               case REVERSE -> Globals.mc.player.getXRot() + 180.0F;
               case DOWN -> 90.0F;
               case UP -> -90.0F;
               case STUTTER -> Globals.mc.player.tickCount % 2 == 0 ? 90.0F : -45.0F;
               case OFF -> Globals.mc.player.getXRot();
            };
            if ((Boolean)this.booleanSetting.getValue()) {
               this.pitchValue = Mth.clamp(this.pitchValue, -90.0F, 90.0F);
            }

            RusherHackAPI.getRotationManager().updateRotation(this.yawValue, this.pitchValue);
         }
      }
   }

   public AntiAim() {
      super("AntiAim", "Makes you look crazy", ModuleCategory.MISC);
      Setting[] settings = new Setting[6];
      settings[0] = this.yaw;
      settings[1] = this.pitch;
      settings[2] = this.spinSpeed;
      settings[3] = this.customYaw;
      settings[4] = this.customPitch;
      settings[5] = this.booleanSetting;
      this.registerSettings(settings);
   }
}
