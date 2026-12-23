package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.module.client.RichPresence;

public final class RichPresenceLargeTextField extends RichPresenceFieldBase {
   public final RichPresence richPresence;

   public RichPresenceLargeTextField(RichPresence richPresence2, String str) {
      super(str);
      this.richPresence = richPresence2;
   }

   @Override
   public String getValue() {
      return this.richPresence.queueLength == -1 ? "Unknown" : String.valueOf(this.richPresence.queueLength);
   }
}
