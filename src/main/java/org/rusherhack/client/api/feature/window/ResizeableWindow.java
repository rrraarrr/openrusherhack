package org.rusherhack.client.api.feature.window;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public abstract class ResizeableWindow extends PinnableWindow {
   public double maxHeight;
   public double maxWidth;
   private double resizeOffsetY;
   public double minHeight;
   public double minWidth = 100.0;
   public boolean resizing;
   private double resizeOffsetX;

   public void setMaxHeight(double d) {
      this.maxHeight = d;
   }

   @Override
   public boolean deserialize(JsonElement element) {
      if (super.deserialize(element)) {
         JsonObject json = element.getAsJsonObject();
         super.width = json.get("width").getAsDouble();
         super.height = json.get("height").getAsDouble();
         return true;
      } else {
         return false;
      }
   }

   public boolean isResizing() {
      return this.resizing;
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      this.resizing = false;
      super.mouseReleased(d, d2, n);
   }

   public void setResizing(boolean flag, double d, double d2) {
      this.resizing = flag;
      this.resizeOffsetX = d;
      this.resizeOffsetY = d2;
   }

   public void setMaxWidth(double d) {
      this.maxWidth = d;
   }

   public void setMinHeight(double d) {
      this.minHeight = d;
   }

   public void setMinWidth(double d) {
      this.minWidth = d;
   }

   public ResizeableWindow(String str, double d, double d2) {
      super(str, d, d2);
      this.minHeight = 50.0;
      this.maxWidth = -1.0;
      this.maxHeight = -1.0;
      this.resizing = false;
   }

   @Override
   public void mouseMoved(double d, double d2) {
      if (this.resizing) {
         super.width = d - this.resizeOffsetX;
         super.height = d2 - this.resizeOffsetY;
         if (this.minWidth > 0.0 && super.width < this.minWidth) {
            super.width = this.minWidth;
         }

         if (this.minHeight > 0.0 && super.height < this.minHeight) {
            super.height = this.minHeight;
         }

         if (this.maxWidth > 0.0 && super.width > this.maxWidth) {
            super.width = this.maxWidth;
         }

         if (this.maxHeight > 0.0 && super.height > this.maxHeight) {
            super.height = this.maxHeight;
         }
      }

      super.mouseMoved(d, d2);
   }

   @Override
   public JsonElement serialize() {
      JsonObject json = super.serialize().getAsJsonObject();
      json.addProperty("width", this.width);
      json.addProperty("height", this.height);
      return json;
   }

   public ResizeableWindow(String str, double d, double d2, double d3, double d4) {
      super(str, d, d2, d3, d4);
      this.minHeight = 50.0;
      this.maxWidth = -1.0;
      this.maxHeight = -1.0;
      this.resizing = false;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      return super.mouseClicked(d, d2, n);
   }
}
