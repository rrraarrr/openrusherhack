package org.rusherhack.client.impl.module.render;
public enum TracersTarget {
   FEET,
   BODY,
   HEAD;

   private static final TracersTarget[] $VALUES = $values();

   static {
   }

   private static TracersTarget[] $values() {
      TracersTarget[] tracersTargets = new TracersTarget[]{FEET, null, null};
      tracersTargets[1] = BODY;
      tracersTargets[2] = HEAD;
      return tracersTargets;
   }
}
