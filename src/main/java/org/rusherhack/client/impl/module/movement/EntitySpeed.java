package org.rusherhack.client.impl.module.movement;
import java.text.DecimalFormat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class EntitySpeed extends ToggleableModule {
   private int lagbackCooldown;
   private final DecimalFormat decimalFormat;
   private final BooleanSetting tPSSync = new BooleanSetting("TPSSync", "Syncs speed to the server TPS", false);
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 2.0F, 0.0F, 10.0F);
   private final BooleanSetting strict = new BooleanSetting("Strict", "Pause when approaching obstacle", false);

   public EntitySpeed() {
      super("EntitySpeed", "Make entities go faster", ModuleCategory.MOVEMENT);
      this.decimalFormat = new DecimalFormat("#.##");
      this.lagbackCooldown = 0;
      this.registerSettings(this.speed, this.tPSSync, this.strict);
   }

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      Entity entity;
      if ((entity = Globals.mc.player.getControlledVehicle()) != null) {
         float f2 = this.tPSSync.getValue() ? RusherHackAPI.getServerState().getTPS() / 20.0F : 1.0F;
         double[] doubles = PlayerUtils.getDirectionalSpeed(Globals.mc.player, Globals.mc.player.getYRot(), this.speed.getValue() / 5.0F * f2);
         if ((Boolean)this.strict.getValue()) {
            Vec3 vec = entity.position().add(0.0, 0.4, 0.0);
            double d = doubles[0] * 10.0;
            if (RaycastHelper.raycast(vec, vec.add(d, 0.0, doubles[1] * 10.0), Block.COLLIDER, Fluid.NONE, entity).getType() == Type.BLOCK) {
               this.lagbackCooldown = 10;
            }

            if (this.lagbackCooldown > 0) {
               this.lagbackCooldown--;
               return;
            }
         }

         double d2 = doubles[0];
         entity.setDeltaMovement(new Vec3(d2, entity.getDeltaMovement().y, doubles[1]));
      }
   }

   @Override
   public String getMetadata() {
      return this.decimalFormat.format(this.speed.getValue());
   }

   @Override
   public void onEnable() {
      this.lagbackCooldown = 0;
   }
}
