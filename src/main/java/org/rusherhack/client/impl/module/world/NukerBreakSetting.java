package org.rusherhack.client.impl.module.world;
public enum NukerBreakSetting {
   NORMAL,
   PACKET;

   private static final NukerBreakSetting[] $VALUES = $values();

   static {
   }

   private static NukerBreakSetting[] $values() {
      NukerBreakSetting[] nukerBreakSettings = new NukerBreakSetting[]{NORMAL, null};
      nukerBreakSettings[1] = PACKET;
      return nukerBreakSettings;
   }
}
