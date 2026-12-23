package org.rusherhack.client.impl.module.world;
public enum NukerPriority {
   CLOSEST,
   HIGHEST,
   FASTEST;

   private static final NukerPriority[] $VALUES = $values();

   static {
   }

   private static NukerPriority[] $values() {
      NukerPriority[] nukerPrioritys = new NukerPriority[]{CLOSEST, null, null};
      nukerPrioritys[1] = HIGHEST;
      nukerPrioritys[2] = FASTEST;
      return nukerPrioritys;
   }
}
