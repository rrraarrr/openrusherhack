package org.rusherhack.client.api.ui.panel;

import org.rusherhack.client.api.render.IRenderable2D;
import org.rusherhack.core.interfaces.IClickable;
import org.rusherhack.core.interfaces.ITypeable;

public interface IPanelItem extends IRenderable2D, IClickable, ITypeable {
   double getWidth();

   double getHeight(boolean flag);

   boolean isHovered(double d, double d2, boolean flag);

   @Override
   default boolean isHovered(double d, double d2) {
      return this.isHovered(d, d2, true);
   }

   default boolean isVisible() {
      return true;
   }
}
