package org.rusherhack.core.interfaces;

public interface IClickable extends IHoverable {
   boolean mouseClicked(double d, double d2, int n);

   default void mouseReleased(double d, double d2, int n) {
   }
}
