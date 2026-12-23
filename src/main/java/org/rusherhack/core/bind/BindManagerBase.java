package org.rusherhack.core.bind;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;

public abstract class BindManagerBase {
   private final Object2ObjectMap<IBindable, IKey> binds = new Object2ObjectArrayMap();

   public void setBind(String str, IKey key) {
      this.binds.keySet().stream().filter(a -> {
         IBindable bindable = a;
         return bindable.getBindReference().equalsIgnoreCase(str);
      }).findFirst().ifPresent(a2 -> this.binds.replace(a2, key));
   }

   public void setBind(IBindable bindable, IKey key) {
      if (key == null) {
         key = NullKey.INSTANCE;
      }

      this.binds.replace(bindable, key);
   }

   public IKey getBind(IBindable bindable) {
      return (IKey)this.binds.getOrDefault(bindable, NullKey.INSTANCE);
   }

   public void unregister(IBindable bindable) {
      this.binds.remove(bindable);
   }

   public void register(IBindable bindable, IKey key) {
      this.binds.put(bindable, key);
   }

   public Object2ObjectMap<IBindable, IKey> getBindRegistry() {
      return Object2ObjectMaps.unmodifiable(this.binds);
   }
}
