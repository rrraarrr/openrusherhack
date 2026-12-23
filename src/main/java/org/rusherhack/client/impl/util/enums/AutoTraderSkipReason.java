package org.rusherhack.client.impl.util.enums;

public enum AutoTraderSkipReason {
   ALREADY_CHECKED,
   NO_PROFESSION,
   OUT_OF_RANGE,
   EMPTY_TRADE_MAP,
   EMPTY_TRADE_LIST,
   EMPTY_WHITELIST;

   private static final AutoTraderSkipReason[] $VALUES = $values();

   static {
   }

   private static AutoTraderSkipReason[] $values() {
      AutoTraderSkipReason[] autoTraderSkipReasons = new AutoTraderSkipReason[6];
      autoTraderSkipReasons[0] = ALREADY_CHECKED;
      autoTraderSkipReasons[1] = NO_PROFESSION;
      autoTraderSkipReasons[2] = OUT_OF_RANGE;
      autoTraderSkipReasons[3] = EMPTY_TRADE_MAP;
      autoTraderSkipReasons[4] = EMPTY_TRADE_LIST;
      autoTraderSkipReasons[5] = EMPTY_WHITELIST;
      return autoTraderSkipReasons;
   }
}
