package org.rusherhack.client.impl.module.render;
public enum TracersMode {
   THREE_DIMENSIONAL,
   TWO_DIMENSIONAL;

   private static final TracersMode[] $VALUES = $values();

   private static TracersMode[] $values() {
      TracersMode[] tracersModes = new TracersMode[]{THREE_DIMENSIONAL, null};
      tracersModes[1] = TWO_DIMENSIONAL;
      return tracersModes;
   }

   static {
   }
}
