package org.rusherhack.client.impl.util.enums;

public enum ChatFilterMode {
   OFF,
   SIMILAR,
   ALL;

   private static final ChatFilterMode[] $VALUES = $values();

   private static ChatFilterMode[] $values() {
      ChatFilterMode[] chatFilterModes = new ChatFilterMode[]{OFF, null, null};
      chatFilterModes[1] = SIMILAR;
      chatFilterModes[2] = ALL;
      return chatFilterModes;
   }

   static {
   }
}
