package org.rusherhack.core.setting;

import java.util.Collection;
import java.util.concurrent.atomic.AtomicBoolean;

public record ListSetting$ListHolder<T>(AtomicBoolean toggled, Collection<T> items) {

   public AtomicBoolean toggled() {
      return this.toggled;
   }

   public Collection<T> list() {
      return this.items;
   }
}
