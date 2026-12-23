package org.rusherhack.client.impl.module.world;
public enum WaypointsMode {
   COORDS,
   DISTANCE,
   NONE;

   private static final WaypointsMode[] $VALUES = $values();

   private static WaypointsMode[] $values() {
      WaypointsMode[] waypointsModes = new WaypointsMode[]{COORDS, null, null};
      waypointsModes[1] = DISTANCE;
      waypointsModes[2] = NONE;
      return waypointsModes;
   }

   static {
   }
}
