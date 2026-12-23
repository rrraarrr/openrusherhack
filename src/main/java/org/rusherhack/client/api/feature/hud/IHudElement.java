package org.rusherhack.client.api.feature.hud;

import org.rusherhack.client.api.render.IRenderable2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.core.feature.IFeatureConfigurable;
import org.rusherhack.core.interfaces.IDraggable;
import org.rusherhack.core.interfaces.ITickable;
import org.rusherhack.core.interfaces.IToggleable;
import org.rusherhack.core.serialize.JsonSerializable;

public interface IHudElement extends IFeatureConfigurable, IRenderable2D, IToggleable, ITickable, IDraggable, JsonSerializable {
   default boolean shouldDrawBackground() {
      return true;
   }

   @Deprecated(forRemoval = true)
   default void renderContent(RenderContext context, int n, int n2) {
      this.renderContent(context, (double)n, (double)n2);
   }

   default void renderContent(RenderContext context, double d, double d2) {
      this.renderContent(context, (int)d, (int)d2);
   }
}
