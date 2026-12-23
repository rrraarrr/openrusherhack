package org.rusherhack.core.interfaces;

public interface IDraggable extends IClickable {
   void mouseMoved(double d, double d2);

   default boolean isDragging() {
      return false;
   }
}
