package org.rusherhack.client.impl.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.system.waypoint.Waypoint;
import org.rusherhack.client.api.utils.objects.Dimension;

public final class WaypointListConfig extends JsonListConfig<Waypoint> {
   public Waypoint deserializeWaypoint(JsonElement element) {
      JsonObject json = element.getAsJsonObject();
      String str = json.get("name").getAsString();
      String str2 = json.get("server").getAsString();
      double d = json.get("x").getAsDouble();
      double d2 = json.get("y").getAsDouble();
      double d3 = json.get("z").getAsDouble();
      String str3 = json.get("dimension").getAsString().toLowerCase();
      boolean flag = json.get("enabled").getAsBoolean();
      Dimension dimension;
      if (str3.contains("overworld")) {
         dimension = Dimension.OVERWORLD;
      } else if (str3.contains("nether")) {
         dimension = Dimension.NETHER;
      } else if (str3.contains("end")) {
         dimension = Dimension.END;
      } else {
         dimension = Dimension.OVERWORLD;
      }

      Waypoint waypoint = new Waypoint(str, str2, new Vec3(d, d2, d3), dimension);
      waypoint.setEnabled(flag);
      return waypoint;
   }

   public void addWaypoint(Waypoint waypoint) {
      super.appendItem(waypoint);
      RusherHackClient.rusherHackClient.getConfigManager().saveConfig(this);
   }

   public WaypointListConfig() {
      super("waypoints");
   }
   public org.rusherhack.client.api.system.waypoint.Waypoint fromJsonElement(com.google.gson.JsonElement _a0) { return this.deserializeWaypoint(_a0); }
   public void appendItem(org.rusherhack.client.api.system.waypoint.Waypoint _a0) { this.addWaypoint(_a0); }
}
