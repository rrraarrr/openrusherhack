package org.rusherhack.client.impl.module.world;
public enum NukerMode {
   SURVIVAL,
   CREATIVE;

   private static final NukerMode[] $VALUES = $values();

   private static NukerMode[] $values() {
      NukerMode[] nukerModes = new NukerMode[]{SURVIVAL, null};
      nukerModes[1] = CREATIVE;
      return nukerModes;
   }

   static {
   }
}
