package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.player.PacketLogger;

import java.util.Map.Entry;
import java.util.function.Supplier;
import org.rusherhack.core.setting.BooleanSetting;

public final class PacketLoggerIncomingGroupToggle extends BooleanSetting {
   public final Entry entry;

   public PacketLoggerIncomingGroupToggle(PacketLogger packetLogger, String str, Boolean flag, Entry entry2) {
      super(str, flag);
      this.entry = entry2;
   }

   @Override
   public String getDisplayName() {
      return (String)((Supplier)this.entry.getValue()).get();
   }
}
