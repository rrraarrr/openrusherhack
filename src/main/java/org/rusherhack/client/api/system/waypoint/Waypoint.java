package org.rusherhack.client.api.system.waypoint;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.serialize.JsonSerializable;
import org.rusherhack.core.setting.Setting;

public final class Waypoint implements INamed, JsonSerializable {
   private Vec3 vec3;
   private String name;
   private boolean enabled;
   private String server;
   private Dimension dimension;

   public Waypoint(String str, String str2, Vec3 vec, Dimension dimension2) {
      super();

      this.enabled = true;
      this.name = str;
      this.server = str2;
      this.vec3 = vec;
      this.dimension = dimension2;
   }

   public void setEnabled(boolean flag) {
      this.enabled = flag;
   }

   public Vec3 getPos() {
      return this.vec3;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public String getServer() {
      return this.server;
   }

   public void setName(String str) {
      this.name = str;
   }

   public JsonElement serialize() {
      JsonObject json = new JsonObject();
      json.addProperty("name", this.name);
      json.addProperty("server", this.server);
      json.addProperty("x", this.vec3.x);
      json.addProperty("y", this.vec3.y);
      json.addProperty("z", this.vec3.z);
      json.addProperty("dimension", this.dimension.name());
      json.addProperty("enabled", this.enabled);
      return json;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setServer(String str) {
      this.server = str;
   }

   public boolean deserialize(JsonElement element) {
      return false;
   }

   public void setPos(Vec3 vec) {
      this.vec3 = vec;
   }

   public Dimension getDimension() {
      return this.dimension;
   }

   public void setDimension(Dimension dimension2) {
      this.dimension = dimension2;
   }
}
