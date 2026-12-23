package org.rusherhack.client.impl.util.enums;

public enum TaskbarSide {
   BOTTOM,
   TOP;

   private static final TaskbarSide[] $VALUES = $values();

   static {
   }

   private static TaskbarSide[] $values() {
      TaskbarSide[] taskbarSides = new TaskbarSide[]{BOTTOM, null};
      taskbarSides[1] = TOP;
      return taskbarSides;
   }
}
