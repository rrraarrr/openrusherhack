package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.player.PacketLogger;

import java.util.Iterator;
import org.rusherhack.core.setting.BooleanSetting;

public final class PacketLoggerOutgoingGroupToggle extends BooleanSetting {
   public final PacketLogger packetLogger;

   public void onToggle(Boolean flag) {
      boolean flag2 = this.packetLogger.packetTypeMap.values().stream().anyMatch(a -> {
         if (!(Boolean)a.getValue()) {
            return true;
         } else {
            return false;
         }
      });

      for (Iterator it = this.packetLogger.packetTypeMap.values().iterator(); it.hasNext(); ) {
         ((BooleanSetting)it.next()).setValue(flag2);
      }
   }

   public PacketLoggerOutgoingGroupToggle(PacketLogger packetLogger2, String str, Boolean flag) {
      super(str, flag);
      this.packetLogger = packetLogger2;
   }

   @Override
   public void setValue(java.lang.Boolean flag) { this.onToggle(flag); }
}
