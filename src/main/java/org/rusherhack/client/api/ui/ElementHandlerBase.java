package org.rusherhack.client.api.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.IRenderable2D;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.core.interfaces.IClickable;
import org.rusherhack.core.interfaces.IDraggable;
import org.rusherhack.core.interfaces.IHideable;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.interfaces.IScrollable;
import org.rusherhack.core.interfaces.ITickable;
import org.rusherhack.core.interfaces.IToggleable;
import org.rusherhack.core.interfaces.ITypeable;
import org.rusherhack.core.serialize.JsonSerializable;

public abstract class ElementHandlerBase<T extends ElementBase>
   implements Globals,
   IRenderable2D,
   IDraggable,
   IScrollable,
   ITypeable,
   ITickable,
   JsonSerializable {
   private final boolean fixedScale;
   public boolean positionsInitialized = false;

   public boolean consumeMouseScroll(double d, double d2, double d3) {
      List list = this.getElements();
      ListIterator it = list.listIterator(list.size());

      label23:
      while (true) {
         for (ListIterator it2 = it; it2.hasPrevious(); it2 = it) {
            ElementBase elementBase = (ElementBase)it.previous();
            if (this.isEnabled((T)elementBase)) {
               if (elementBase instanceof IScrollable && this.consumeElementMouseScroll((T)elementBase, d, d2, d3)) {
                  break label23;
               }
               continue label23;
            }
         }

         return false;
      }

      return true;
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      Matrix3x2fStack pose;
      Matrix3x2fStack pose2 = pose = context.pose();
      float f = this.getScale();
      double d3 = d / f;
      double d4 = d2 / f;
      pose2.pushMatrix();
      pose.translate(0.0F, 0.0F);
      pose.scale(f, f);
      this.renderElements(context, d3, d4);
      pose.popMatrix();
   }

   public float getScale() {
      return this.fixedScale ? 1.0F : 2.0F / Globals.mc.getWindow().getGuiScale();
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      float f = this.getScale();
      double d3 = d / f;
      double d4 = d2 / f;
      return this.consumeMouseClick(d3, d4, n);
   }

   public boolean consumeElementMouseScroll(T t, double d, double d2, double d3) {
      return t instanceof IScrollable ? ((IScrollable)t).mouseScrolled(d, d2, d3) : false;
   }

   public boolean deserialize(JsonElement element) {
      Iterator it = element.getAsJsonArray().iterator();

      while (it.hasNext()) {
         JsonElement element2;
         if (!(element2 = (JsonElement)it.next()).isJsonObject()) {
         } else {
            JsonObject json;
            if (!(json = element2.getAsJsonObject()).has("name")) {
            } else {
               String str = json.get("name").getAsString();
               this.getElement(str).ifPresentOrElse(a -> {
                  if (a instanceof JsonSerializable) {
                     ((JsonSerializable)a).deserialize(json);
                     this.moveElementToTop((T)a);
                  }
               }, () -> {});
            }
         }
      }

      this.positionsInitialized = true;
      return true;
   }

   public boolean isElementHovered(T t, double d, double d2) {
      double x = t.getX();
      double y = t.getY();
      ScaledElementBase scaledElementBase;
      double d3 = t instanceof ScaledElementBase ? (scaledElementBase = (ScaledElementBase)t).getScaledWidth() : t.getWidth();
      double d4 = t instanceof ScaledElementBase ? ((ScaledElementBase)t).getScaledHeight() : t.getHeight();
      if (d >= x && d <= x + d3 && d2 >= y && d2 <= y + d4) {
         return true;
      } else {
         return false;
      }
   }

   public abstract void moveElementToTop(T t);

   public void renderElement(T t, RenderContext context, double d, double d2) {
      if (t instanceof IRenderable2D renderable2D) {
         Matrix3x2fStack pose;
         (pose = context.pose()).pushMatrix();
         pose.translate((float)t.getX(), (float)t.getY());
         renderable2D.render(context, d, d2);
         pose.popMatrix();
      }
   }

   public boolean consumeElementCharTyped(T t, char ch) {
      return t instanceof ITypeable ? ((ITypeable)t).charTyped(ch) : false;
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      float f = this.getScale();
      double d4 = d / f;
      double d5 = d2 / f;
      return this.consumeMouseScroll(d4, d5, d3);
   }

   public boolean isEnabled(T t) {
      if (t instanceof IToggleable && !((IToggleable)t).isToggled()) {
         return false;
      }

      if (t instanceof IHideable && ((IHideable)t).isHidden()) {
         return false;
      }

      return true;
   }

   @Override
   public void mouseMoved(double d, double d2) {
      float f = this.getScale();
      double d3 = d / f;
      double d4 = d2 / f;
      this.consumeMouseMove(d3, d4);
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      List list = this.getElements();
      ListIterator it = list.listIterator(list.size());
      boolean flag = false;

      label23:
      while (true) {
         for (ListIterator it2 = it; it2.hasPrevious(); it2 = it) {
            ElementBase elementBase = (ElementBase)it.previous();
            if (this.isEnabled((T)elementBase)) {
               if (elementBase instanceof ITypeable && this.consumeElementKeyTyped((T)elementBase, n, n2, n3)) {
                  break label23;
               }
               continue label23;
            }
         }

         return flag;
      }

      return true;
   }

   public JsonElement serialize() {
      JsonArray array = new JsonArray();
      Iterator it = this.getElements().iterator();

      while (it.hasNext()) {
         ElementBase elementBase;
         JsonSerializable jsonSerializable;
         if ((elementBase = (ElementBase)it.next()) instanceof JsonSerializable && (jsonSerializable = (JsonSerializable)elementBase).shouldSerialize(false)) {
            array.add((JsonElement)jsonSerializable.serialize());
         }
      }

      return array;
   }

   public boolean consumeElementMouseRelease(T t, double d, double d2, int n) {
      if (t instanceof IClickable) {
         ((IClickable)t).mouseReleased(d, d2, n);
      }

      return false;
   }

   public boolean consumeElementMouseMove(T t, double d, double d2) {
      if (t instanceof IDraggable) {
         ((IDraggable)t).mouseMoved(d, d2);
      }

      return false;
   }

   public boolean consumeMouseClick(double d, double d2, int n) {
      List list = this.getElements();
      ListIterator it = list.listIterator(list.size());

      ElementBase elementBase;
      label23:
      while (true) {
         for (ListIterator it2 = it; it2.hasPrevious(); it2 = it) {
            elementBase = (ElementBase)it.previous();
            if (this.isEnabled((T)elementBase)) {
               if (elementBase instanceof IClickable && this.consumeElementMouseClick((T)elementBase, d, d2, n)) {
                  break label23;
               }
               continue label23;
            }
         }

         return false;
      }

      this.moveElementToTop((T)elementBase);
      return true;
   }

   public void consumeMouseMove(double d, double d2) {
      Iterator it = this.getElements().iterator();

      label23:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            ElementBase elementBase = (ElementBase)it.next();
            if (this.isEnabled((T)elementBase)) {
               if (elementBase instanceof IDraggable && this.consumeElementMouseMove((T)elementBase, d, d2)) {
                  break label23;
               }
               continue label23;
            }
         }

         return;
      }
   }

   public void consumeMouseRelease(double d, double d2, int n) {
      Iterator it = this.getElements().iterator();

      while (it.hasNext()) {
         ElementBase elementBase;
         if ((elementBase = (ElementBase)it.next()) instanceof IClickable && this.consumeElementMouseRelease((T)elementBase, d, d2, n)) {
            return;
         }
      }
   }

   @Override
   public boolean isHovered(double d, double d2) {
      Iterator it = this.getElements().iterator();

      label23:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            ElementBase elementBase = (ElementBase)it.next();
            if (this.isEnabled((T)elementBase)) {
               if (elementBase instanceof IClickable && ((IClickable)elementBase).isHovered(d, d2)) {
                  break label23;
               }
               continue label23;
            }
         }

         return false;
      }

      return true;
   }

   public Optional<T> getElement(String str) {
      Iterator it = this.getElements().iterator();

      while (it.hasNext()) {
         ElementBase elementBase;
         if ((elementBase = (ElementBase)it.next()) instanceof INamed && ((INamed)elementBase).getName().equalsIgnoreCase(str)) {
            return Optional.of((T)elementBase);
         }
      }

      return Optional.empty();
   }

   @Override
   public boolean charTyped(char ch) {
      List list = this.getElements();
      ListIterator it = list.listIterator(list.size());
      boolean flag = false;

      label23:
      while (true) {
         for (ListIterator it2 = it; it2.hasPrevious(); it2 = it) {
            ElementBase elementBase = (ElementBase)it.previous();
            if (this.isEnabled((T)elementBase)) {
               if (elementBase instanceof ITypeable && this.consumeElementCharTyped((T)elementBase, ch)) {
                  break label23;
               }
               continue label23;
            }
         }

         return flag;
      }

      return true;
   }

   public boolean consumeElementMouseClick(T t, double d, double d2, int n) {
      return t instanceof IClickable ? ((IClickable)t).mouseClicked(d, d2, n) : false;
   }

   public boolean consumeElementKeyTyped(T t, int n, int n2, int n3) {
      return t instanceof ITypeable ? ((ITypeable)t).keyTyped(n, n2, n3) : false;
   }

   public abstract void initialize();

   public void renderElements(RenderContext context, double d, double d2) {
      IRenderer2D renderer;
      boolean flag;
      if (!(flag = (renderer = this.getRenderer()).isBuilding())) {
         renderer.begin(context.graphics(), this.getFontRenderer());
      }

      Iterator it = this.getElements().iterator();

      while (it.hasNext()) {
         ElementBase elementBase = (ElementBase)it.next();
         if (!this.isEnabled((T)elementBase)) {
         } else {
            this.renderElement((T)elementBase, context, d, d2);
         }
      }

      if (!flag) {
         renderer.end();
      }
   }

   @Override
   public void tick() {
      Iterator it = this.getElements().iterator();

      label21:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            ElementBase elementBase = (ElementBase)it.next();
            if (this.isEnabled((T)elementBase)) {
               if (elementBase instanceof ITickable) {
                  ((ITickable)elementBase).tick();
               }
               continue label21;
            }
         }

         return;
      }
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      float f = this.getScale();
      double d3 = d / f;
      double d4 = d2 / f;
      this.consumeMouseRelease(d3, d4, n);
   }

   @Override
   public boolean shouldSerialize(boolean flag) {
      return this.positionsInitialized;
   }

   public abstract void setDefaultPositions();

   public ElementHandlerBase(boolean flag) {
      this.fixedScale = flag;
   }

   public abstract List<T> getElements();
}
