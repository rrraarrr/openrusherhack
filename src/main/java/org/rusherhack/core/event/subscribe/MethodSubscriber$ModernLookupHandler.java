package org.rusherhack.core.event.subscribe;

import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import sun.misc.Unsafe;

public final class MethodSubscriber$ModernLookupHandler extends MethodSubscriber$LookupHandler {
   @Override
   public Lookup lookup(Class<?> cls) {
      try {
         Field field = Unsafe.class.getDeclaredField("theUnsafe");
         field.setAccessible(true);
         Unsafe unsafe = (Unsafe)field.get(null);
         Field field2 = Lookup.class.getDeclaredField("IMPL_LOOKUP");
         Lookup lookup = (Lookup)unsafe.getObject(unsafe.staticFieldBase(field2), unsafe.staticFieldOffset(field2));
         return lookup.in(cls);
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(e);
      }
   }
}
