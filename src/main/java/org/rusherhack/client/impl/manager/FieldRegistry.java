package org.rusherhack.client.impl.manager;

import java.util.HashMap;
import org.rusherhack.client.api.system.IFieldRegistry;
import org.rusherhack.client.api.system.IFieldRegistry$Accessor;

public final class FieldRegistry implements IFieldRegistry {
   private final HashMap<Object, HashMap<String, IFieldRegistry$Accessor>> fields = new HashMap<>();

   @Override
   public void registerField(Object obj, String str, IFieldRegistry$Accessor accessor) {
      if (!this.fields.containsKey(obj)) {
         this.fields.put(obj, new HashMap<>());
      }

      this.fields.get(obj).put(str, accessor);
   }

   @Override
   public <T> T accessField(Object obj, String str) {
      if (!this.fields.containsKey(obj)) {
         return null;
      }

      HashMap map;
      return (T)(!(map = this.fields.get(obj)).containsKey(str) ? null : ((IFieldRegistry$Accessor)map.get(str)).getValue());
   }
}
