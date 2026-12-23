package org.rusherhack.client.impl.module.chat;
public enum ExtraChatAnimations {
   OFF,
   SLIDE_UP,
   SLIDE_RIGHT;

   private static final ExtraChatAnimations[] $VALUES = $values();

   private static ExtraChatAnimations[] $values() {
      ExtraChatAnimations[] extraChatAnimationsArray = new ExtraChatAnimations[]{OFF, null, null};
      extraChatAnimationsArray[1] = SLIDE_UP;
      extraChatAnimationsArray[2] = SLIDE_RIGHT;
      return extraChatAnimationsArray;
   }

   static {
   }
}
