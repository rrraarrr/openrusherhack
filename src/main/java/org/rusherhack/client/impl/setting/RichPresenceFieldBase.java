package org.rusherhack.client.impl.setting;

public abstract class RichPresenceFieldBase {
   public final String key;

   public RichPresenceFieldBase(String str) {
      this.key = str;
   }

   public String getPlaceholder() {
      return "%" + this.key + "%";
   }

   public abstract String getValue();
}
