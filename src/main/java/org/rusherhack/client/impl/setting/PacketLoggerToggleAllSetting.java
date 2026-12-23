package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.player.PacketLogger;

import java.util.Iterator;
import org.rusherhack.core.setting.BooleanSetting;

public final class PacketLoggerToggleAllSetting extends BooleanSetting {
   public final PacketLogger packetLogger;

   public PacketLoggerToggleAllSetting(PacketLogger packetLogger2, String str, Boolean flag) {
      super(str, flag);
      this.packetLogger = packetLogger2;
   }

   public void toggleAll(Boolean flag) {
      boolean flag2 = this.packetLogger.packetTypeMap2.values().stream().anyMatch(a -> {
         if (!(Boolean)a.getValue()) {
            return true;
         } else {
            return false;
         }
      });

      for (Iterator it = this.packetLogger.packetTypeMap2.values().iterator(); it.hasNext(); ) {
         ((BooleanSetting)it.next()).setValue(flag2);
      }
   }

   @Override
   public void setValue(java.lang.Boolean flag) { this.toggleAll(flag); }
}
