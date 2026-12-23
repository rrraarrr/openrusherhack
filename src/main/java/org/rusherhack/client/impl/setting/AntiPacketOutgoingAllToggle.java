package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.misc.AntiPacket;

import java.util.Iterator;
import org.rusherhack.core.setting.BooleanSetting;

public final class AntiPacketOutgoingAllToggle extends BooleanSetting {
   public final AntiPacket antiPacket;

   public AntiPacketOutgoingAllToggle(AntiPacket antiPacket2, String str, Boolean flag) {
      super(str, flag);
      this.antiPacket = antiPacket2;
   }

   public void toggleAll(Boolean flag) {
      boolean flag2 = this.antiPacket.packetTypeMap2.values().stream().anyMatch(a -> {
         if (!(Boolean)a.getValue()) {
            return true;
         } else {
            return false;
         }
      });

      for (Iterator it = this.antiPacket.packetTypeMap2.values().iterator(); it.hasNext(); ) {
         ((BooleanSetting)it.next()).setValue(flag2);
      }
   }

   @Override
   public void setValue(java.lang.Boolean flag) { this.toggleAll(flag); }
}
