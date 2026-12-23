package org.rusherhack.core.bind.key;

public interface IKey {
   default String getDisplayLabel() {
      return this.getLabel(true);
   }

   String getLabel(boolean flag);

   boolean isKeyDown();
}
