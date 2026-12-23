package org.rusherhack.client.impl.module.world;
public enum NukerTargeting {
   WHITELIST,
   SELECTIVE,
   ALL;

   private static final NukerTargeting[] $VALUES = $values();

   private static NukerTargeting[] $values() {
      NukerTargeting[] nukerTargetings = new NukerTargeting[]{WHITELIST, null, null};
      nukerTargetings[1] = SELECTIVE;
      nukerTargetings[2] = ALL;
      return nukerTargetings;
   }

   static {
   }
}
