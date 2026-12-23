package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.ItemEnchantHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.MathUtils;

public final class WaterSpeed extends ToggleableModule {
   private final BooleanSetting depthStriderRequired = new BooleanSetting("DepthStriderRequired", false);
   private final BooleanSetting vertical = new BooleanSetting("Vertical", true);
   private final NumberSetting<Float> upwardsMult = new NumberSetting<>("UpwardsMult", 2.0F, 0.0F, 5.0F);
   private final NumberSetting<Float> downwardsMult = new NumberSetting<>("DownwardsMult", 2.0F, 0.0F, 5.0F);
   private final NumberSetting<Float> lavaMultiplier = new NumberSetting<>("LavaMultiplier", 0.4F, 0.0F, 10.0F);
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 1.0F, 0.1F, 10.0F);
   private final BooleanSetting lava = new BooleanSetting("Lava", true);

   @Subscribe
   private void onUpdate(EventUpdate event) {
      float f = 0.0F;
      PlayerInput text = PlayerUtils.getInput();
      boolean flag = Globals.mc.player.isInLava();
      if ((Globals.mc.player.isInWater() || (Boolean)this.lava.getValue() && flag)
         && !Globals.mc.player.horizontalCollision
         && !Globals.mc.player.isFallFlying()) {
         float f2 = this.speed.getValue() / 5.0F;
         if (flag) {
            f2 *= this.lavaMultiplier.getValue();
         }

         float f3;
         label39: {
            float f4 = f2;
            if (text.jumping()) {
               f3 = f4 / 2.0F;
               if ((Boolean)this.vertical.getValue()) {
                  f3 *= this.upwardsMult.getValue();
                  f = f2;
                  break label39;
               }
            } else if (text.sneaking()) {
               f3 = -f2 / 2.0F;
               if ((Boolean)this.vertical.getValue()) {
                  if (flag) {
                     f3 = (float)Globals.mc.player.getDeltaMovement().y;
                  }

                  f3 *= this.downwardsMult.getValue();
                  f = f2;
                  break label39;
               }
            } else {
               f3 = -0.003F;
            }

            f = f2;
         }

         double[] doubles = PlayerUtils.getDirectionalSpeed(f);
         double d = Globals.mc.player.getDeltaMovement().x;
         double d2 = Globals.mc.player.getDeltaMovement().z;
         if (ItemEnchantHelper.hasDepthStrider(Globals.mc.player) || !(Boolean)this.depthStriderRequired.getValue()) {
            d = MathUtils.interpolate(doubles[0], d, 0.6);
            d2 = MathUtils.interpolate(doubles[1], d2, 0.6);
         }

         Globals.mc.player.setDeltaMovement(d, f3, d2);
      }
   }

   public WaterSpeed() {
      super("WaterSpeed", "Go faster in water", ModuleCategory.MOVEMENT);
      this.vertical.addSubSettings(this.upwardsMult, this.downwardsMult);
      this.registerSettings(this.lava, this.depthStriderRequired, this.speed, this.vertical, this.lavaMultiplier);
   }
}
