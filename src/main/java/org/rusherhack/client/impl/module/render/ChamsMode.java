package org.rusherhack.client.impl.module.render;
public enum ChamsMode {
   NORMAL,
   FILL;

   private static final ChamsMode[] $VALUES = $values();

   static {
   }

   private static ChamsMode[] $values() {
      ChamsMode[] chamsModes = new ChamsMode[]{NORMAL, null};
      chamsModes[1] = FILL;
      return chamsModes;
   }
}
