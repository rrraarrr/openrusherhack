package org.rusherhack.client.impl.module.movement;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.Boat;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinLocalPlayer;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class EntityControl extends ToggleableModule {
   public final BooleanSetting control = new BooleanSetting("Control", true);
   private final BooleanSetting boatFixYaw = new BooleanSetting("BoatFixYaw", false);
   public static EntityControl INSTANCE;
   private final BooleanSetting horseJump = new BooleanSetting("HorseJump", true);

   public EntityControl() {
      super("EntityControl", "Ride entities without saddles and modify their speed", ModuleCategory.MOVEMENT);
      INSTANCE = this;
      this.registerSettings(this.control, this.horseJump, this.boatFixYaw);
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if ((Boolean)this.horseJump.getValue()) {
         ((IMixinLocalPlayer)Globals.mc.player).setJumpRidingScale(1.0F);
      }

      Entity entity;
      if ((Boolean)this.boatFixYaw.getValue() && (entity = Globals.mc.player.getVehicle()) instanceof Boat) {
         ((Boat)entity).setYRot(Globals.mc.player.getYRot());
      }
   }
}
