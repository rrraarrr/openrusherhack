package org.rusherhack.client.api.feature.window;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.rusherhack.core.interfaces.IPinnable;

public abstract class PinnableWindow extends Window implements IPinnable {
   private boolean pinned = false;

   public PinnableWindow(String str, double d, double d2) {
      super(str, d, d2);
   }

   @Override
   public boolean deserialize(JsonElement element) {
      if (super.deserialize(element)) {
         JsonObject json;
         if ((json = element.getAsJsonObject()).has("pinned")) {
            this.pinned = json.get("pinned").getAsBoolean();
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void setPinned(boolean flag) {
      this.pinned = flag;
   }

   @Override
   public boolean isPinned() {
      return this.pinned;
   }

   public PinnableWindow(String str, double d, double d2, double d3, double d4) {
      super(str, d, d2, d3, d4);
   }

   @Override
   public JsonElement serialize() {
      JsonObject json = super.serialize().getAsJsonObject();
      json.addProperty("pinned", this.pinned);
      return json;
   }
}
