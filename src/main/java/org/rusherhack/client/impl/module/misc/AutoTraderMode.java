package org.rusherhack.client.impl.module.misc;
public enum AutoTraderMode {
   ALL,
   WHITELIST;

   private static final AutoTraderMode[] $VALUES = $values();

   static {
   }

   private static AutoTraderMode[] $values() {
      AutoTraderMode[] autoTraderModes = new AutoTraderMode[]{ALL, null};
      autoTraderModes[1] = WHITELIST;
      return autoTraderModes;
   }
}
