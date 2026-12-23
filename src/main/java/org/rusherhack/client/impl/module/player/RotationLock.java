package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.system.waypoint.Waypoint;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.client.impl.events.game.EventEntityTurn;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class RotationLock extends ToggleableModule {
   private final BooleanSetting custom = new BooleanSetting("Custom", false);
   private final NumberSetting<Float> yaw = new NumberSetting<>("Yaw", 0.0F, -180.0F, 180.0F).incremental(45.0);
   private final BooleanSetting hard = new BooleanSetting("Hard", false);
   private final BooleanSetting pitch = new BooleanSetting("Pitch", false);
   private final NumberSetting<Float> pitch2 = new NumberSetting<>("Pitch", 0.0F, -90.0F, 90.0F).incremental(1.0);
   private final BooleanSetting yaw2 = new BooleanSetting("Yaw", true);
   private final BooleanSetting custom2 = new BooleanSetting("Custom", false);
   private final NumberSetting<Integer> angles = new NumberSetting<>("Angles", 8, 4, 24).setVisibility(() -> !(Boolean)this.custom2.getValue());
   private final BooleanSetting waypointLock = new BooleanSetting("WaypointLock", false);
   private final NumberSetting<Integer> angles2 = new NumberSetting<>("Angles", 8, 4, 24).setVisibility(() -> !(Boolean)this.custom.getValue());
   private final StringSetting name = new StringSetting("Name", "waypoint name here").setNameVisible(false);

   public RotationLock() {
      super("RotationLock", "Lock your yaw and pitch", ModuleCategory.PLAYER);
      this.yaw2.addSubSettings(this.angles, this.custom2);
      this.custom2.addSubSettings(new Setting[]{this.yaw});
      this.pitch.addSubSettings(this.angles2, this.custom);
      this.custom.addSubSettings(new Setting[]{this.pitch2});
      this.waypointLock.addSubSettings(new Setting[]{this.name});
      this.registerSettings(this.yaw2, this.pitch, this.waypointLock, this.hard);
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      this.updateTargetRotation();
   }

   private void updateTargetRotation() {
      int n = 360 / this.angles.getValue();
      int n2 = 360 / this.angles2.getValue();
      float f = this.custom2.getValue() ? this.yaw.getValue() : Math.round(Globals.mc.player.getYRot() / n) * n;
      float f2 = this.custom.getValue() ? this.pitch2.getValue() : Math.round(Globals.mc.player.getXRot() / n2) * n2;
      Waypoint waypoint;
      if ((Boolean)this.waypointLock.getValue() && (waypoint = RusherHackClient.rusherHackClient.getWaypointManager().getWaypointForCurrentServer((String)this.name.getValue())) != null) {
         float[] floats = RotationUtils.getRotations(waypoint.getPos());
         f = floats[0];
         f2 = floats[1];
      }

      if ((Boolean)this.yaw2.getValue()) {
         Globals.mc.player.setYRot(f);
         if (Globals.mc.player.getControlledVehicle() != null) {
            Globals.mc.player.getControlledVehicle().setYRot(f);
         }
      }

      if ((Boolean)this.pitch.getValue()) {
         Globals.mc.player.setXRot(f2);
         if (Globals.mc.player.getControlledVehicle() != null) {
            Globals.mc.player.getControlledVehicle().setXRot(f2);
         }
      }
   }

   @Subscribe
   private void onEntityTurn(EventEntityTurn event) {
      if (event.getEntity().equals(Globals.mc.player) && (Boolean)this.hard.getValue()) {
         this.updateTargetRotation();
         if ((Boolean)this.yaw2.getValue() && Math.abs(event.getYRot()) > 0.0 || (Boolean)this.pitch.getValue() && Math.abs(event.getXRot()) > 0.0) {
            event.setCancelled(true);
         }
      }
   }
}
