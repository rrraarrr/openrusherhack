package org.rusherhack.core.setting;

public record Setting$ValueHolder(Setting<?> setting, Object object) {
   public Setting<?> setting() {
      return this.setting;
   }

   public Object value() {
      return this.object;
   }
}
