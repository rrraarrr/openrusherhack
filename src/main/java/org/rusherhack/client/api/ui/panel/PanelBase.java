package org.rusherhack.client.api.ui.panel;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import org.rusherhack.client.api.render.IRenderable2D;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.ScaledElementBase;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.interfaces.IClickable;
import org.rusherhack.core.interfaces.IHideable;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.interfaces.IReferenceable;
import org.rusherhack.core.interfaces.IScrollable;
import org.rusherhack.core.interfaces.ITickable;
import org.rusherhack.core.interfaces.ITypeable;
import org.rusherhack.core.serialize.JsonSerializable;

public abstract class PanelBase<T extends IPanelItem>
   extends ScaledElementBase
   implements IRenderable2D,
   ITickable,
   IClickable,
   IScrollable,
   ITypeable,
   IHideable,
   JsonSerializable,
   INamed,
   IReferenceable {
   private final String name;
   private boolean visible = true;
   public final PanelHandlerBase handler;
   public final List<T> items = new ArrayList<>();
   private String displayName;

   public void setVisible(boolean flag) {
      this.visible = flag;
   }

   public T addItem(T t) {
      this.items.add((T)t);
      return (T)t;
   }

   public List<T> getItemList() {
      return this.items;
   }

   public boolean deserialize(JsonElement element) {
      JsonObject json;
      if (element instanceof JsonObject && (json = (JsonObject)element).has("name") && json.get("name").getAsString().equalsIgnoreCase(this.getName())) {
         if (json.has("x") && json.has("y")) {
            double d = json.get("x").getAsDouble();
            double d2 = json.get("y").getAsDouble();
            this.setX(d);
            this.setY(d2);
         }

         if (json.has("visible")) {
            this.setVisible(json.get("visible").getAsBoolean());
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public IFontRenderer getFontRenderer() {
      return this.handler.getFontRenderer();
   }

   @Override
   public String getReferenceKey() {
      return String.format("ui.panel.%s", new Object[]{this.getName().replace(" ", "_").toLowerCase()});
   }

   public void setDisplayName(String str) {
      this.displayName = str;
   }

   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   public T addItem(IFeature feature) {
      return this.addItem(this.createFeatureItem(feature));
   }

   public abstract T createFeatureItem(IFeature feature);

   public void sort() {
   }

   public PanelHandlerBase getPanelHandler() {
      return this.handler;
   }

   public PanelBase(PanelHandlerBase<? extends PanelBase<T>> panelHandlerBase, String str) {
      this.name = this.displayName = str;
      this.handler = panelHandlerBase;
   }

   @Override
   public IRenderer2D getRenderer() {
      return this.handler.getRenderer();
   }

   public JsonElement serialize() {
      JsonObject json = new JsonObject();
      json.addProperty("name", this.getName());
      json.addProperty("x", this.getX());
      json.addProperty("y", this.getY());
      boolean flag = !this.isHidden();

      json.addProperty("visible", flag);
      return json;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public boolean isHidden() {
      if (!this.visible) {
         return true;
      } else {
         return false;
      }
   }
}
