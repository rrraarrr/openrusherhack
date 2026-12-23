package org.rusherhack.client.impl.module.movement;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.MotionPredictor;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.events.player.EventMove$Mount;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.objects.PlayerInput$Builder;
import org.rusherhack.client.impl.events.game.EventKeyMappingDown;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class Safewalk extends ToggleableModule {
   private final BooleanSetting sneak = new BooleanSetting("Sneak", true);
   private final BooleanSetting riding = new BooleanSetting("Riding", "Prevents the entity you are riding from walking off blocks", true);
   public static Safewalk INSTANCE;
   public boolean strictMode;
   private final BooleanSetting slabs = new BooleanSetting("Slabs", true);
   private final BooleanSetting strict = new BooleanSetting("Strict", true);
   public boolean atEdge;

   @Subscribe(priority = -69)
   private void onMoveMount(EventMove$Mount mount) {
      if ((Boolean)this.riding.getValue()) {
         this.clampMovement(mount.getEntity(), mount, false);
      }
   }

   public static boolean isStrictAtEdge() {
      if (INSTANCE.strictMode && INSTANCE.atEdge) {
         return true;
      } else {
         return false;
      }
   }

   public boolean isAirBelow(Entity entity, double d, double d2, double d3) {
      return Globals.mc.level.noCollision(entity, entity.getBoundingBox().move(d, d2, d3));
   }

   public Safewalk() {
      super("Safewalk", "Prevents you from walking off the edge of blocks", ModuleCategory.MOVEMENT);
      INSTANCE = this;
      this.sneak.addSubSettings(new Setting[]{this.strict});
      this.registerSettings(this.slabs, this.riding, this.sneak);
   }

   public void clampMovement(Entity entity, EventMove event, boolean flag) {
      if (entity.onGround() && !(event.getY() > 0.0)) {
         double d = this.slabs.getValue() ? -0.5 : -1.0;
         double x = event.getX();
         double z = event.getZ();
         double d2 = 0.05;
         if (entity.equals(Globals.mc.player)) {
            this.atEdge = this.isAirBelow(Globals.mc.player, x, d, z);
            this.strictMode = flag;
            if (!this.atEdge && flag) {
               Vec3 vec = Globals.mc.player.position();
               Vec3 vec2 = new Vec3(x, 0.0, z);
               Vec3 vec3 = MotionPredictor.predictPosition(vec, vec2, Globals.mc.player, 1);
               float f = Globals.mc.player.getBbWidth();
               Vec3 vec4 = vec3.add(x > 0.0 ? f : -f, Globals.mc.player.getBbHeight(), z > 0.0 ? f : -f);
               this.atEdge = Globals.mc.level.noCollision(Globals.mc.player, new AABB(vec3, vec4).move(0.0, d, 0.0));
               return;
            }
         }

         double d3 = x;

         while (d3 != 0.0 && this.isAirBelow(entity, x, d, 0.0)) {
            d3 = x < d2 && x >= -d2 ? (x = 0.0) : (x > 0.0 ? (x -= d2) : (x += d2));
         }

         d3 = z;

         while (d3 != 0.0 && this.isAirBelow(entity, 0.0, d, z)) {
            d3 = z < d2 && z >= -d2 ? (z = 0.0) : (z > 0.0 ? (z -= d2) : (z += d2));
         }

         d3 = x;

         while (d3 != 0.0 && z != 0.0 && this.isAirBelow(entity, x, d, z)) {
            if (x < d2 && x >= -d2) {
               x = 0.0;
               d3 = z;
            } else if (x > 0.0) {
               x -= d2;
               d3 = z;
            } else {
               x += d2;
               d3 = z;
            }

            if (d3 < d2 && z >= -d2) {
               z = 0.0;
               d3 = x;
            } else if (z > 0.0) {
               z -= d2;
               d3 = x;
            } else {
               z += d2;
               d3 = x;
            }
         }

         event.setX(x);
         event.setZ(z);
      }
   }

   @Subscribe
   private void onInputTick(EventInputTick event) {
      if ((Boolean)this.sneak.getValue() && this.atEdge) {
         PlayerInput$Builder text = event.getInput();
         text.sneak(true);
      }
   }

   @Override
   public void onDisable() {
      this.atEdge = this.strictMode = false;
   }

   @Subscribe(priority = -69)
   public void onMove(EventMove event) {
      this.atEdge = false;
      this.clampMovement(Globals.mc.player, event, (Boolean)this.strict.getValue());
   }

   @Subscribe
   private void onKeyMappingDown(EventKeyMappingDown event) {
      if (this.strictMode && this.atEdge && event.getKeyMapping().equals(Globals.mc.options.keySprint)) {
         event.setDown(false);
      }

      if ((Boolean)this.sneak.getValue() && this.atEdge && event.getKeyMapping().equals(Globals.mc.options.keyShift)) {
         event.setDown(true);
      }
   }
}
