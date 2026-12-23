package org.rusherhack.client.impl.util.enums;

public enum ItemIndicatorSide {
   HORIZONTAL,
   VERTICAL;

   private static final ItemIndicatorSide[] $VALUES = $values();

   private static ItemIndicatorSide[] $values() {
      ItemIndicatorSide[] itemIndicatorSides = new ItemIndicatorSide[]{HORIZONTAL, null};
      itemIndicatorSides[1] = VERTICAL;
      return itemIndicatorSides;
   }

   static {
   }
}
