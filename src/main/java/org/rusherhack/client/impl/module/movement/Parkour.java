package org.rusherhack.client.impl.module.movement;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.MotionPredictor;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.objects.PlayerInput$Builder;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class Parkour extends ToggleableModule {
   private final BooleanSetting onlySprinting = new BooleanSetting("OnlySprinting", "Only jump when sprinting", true);
   private final BooleanSetting slabs = new BooleanSetting("Slabs", "Jump from slabs", true);
   private boolean shouldJump;

   public Parkour() {
      super("Parkour", "Jumps when on the edge of blocks", ModuleCategory.MOVEMENT);
      this.registerSettings(this.onlySprinting, this.slabs);
   }

   @Subscribe
   private void onInputTick(EventInputTick event) {
      if (this.shouldJump && (!(Boolean)this.onlySprinting.getValue() || Globals.mc.player.isSprinting())) {
         PlayerInput$Builder text = event.getInput();
         text.jump(true);
      }
   }

   @Subscribe(priority = -50)
   public void onMove(EventMove event) {
      this.shouldJump = false;
      if (Globals.mc.player.onGround() && !(event.getY() > 0.0)) {
         double d = this.slabs.getValue() ? -0.5 : -1.0;
         double x = event.getX();
         double z = event.getZ();
         this.shouldJump = Safewalk.INSTANCE.isAirBelow(Globals.mc.player, x, d, z);
         if (!this.shouldJump) {
            Vec3 vec = Globals.mc.player.position();
            Vec3 vec2 = new Vec3(x, 0.0, z);
            Vec3 vec3 = MotionPredictor.predictPosition(vec, vec2, Globals.mc.player, 1);
            float f = Globals.mc.player.getBbWidth();
            Vec3 vec4 = vec3.add(x > 0.0 ? f : -f, Globals.mc.player.getBbHeight(), z > 0.0 ? f : -f);
            this.shouldJump = Globals.mc.level.noCollision(Globals.mc.player, new AABB(vec3, vec4).move(0.0, d, 0.0));
         }
      }
   }
}
