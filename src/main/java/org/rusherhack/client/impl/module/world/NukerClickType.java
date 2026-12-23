package org.rusherhack.client.impl.module.world;
public enum NukerClickType {
   LEFT,
   RIGHT;

   private static final NukerClickType[] $VALUES = $values();

   static {
   }

   private static NukerClickType[] $values() {
      NukerClickType[] nukerClickTypes = new NukerClickType[]{LEFT, null};
      nukerClickTypes[1] = RIGHT;
      return nukerClickTypes;
   }
}
