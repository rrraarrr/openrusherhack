package org.rusherhack.client.api.utils.objects;

public final class PlayerMessage$Whisper extends PlayerMessage {
   private final String recipient;

   public String getRecipient() {
      return this.recipient;
   }

   public PlayerMessage$Whisper(String str, String str2, String str3) {
      super(str, str3);
      this.recipient = str2;
   }
}
