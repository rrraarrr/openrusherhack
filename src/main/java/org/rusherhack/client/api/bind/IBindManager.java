package org.rusherhack.client.api.bind;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.rusherhack.core.bind.IBindable;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;

public interface IBindManager {
   void register(IBindable bindable, IKey key);

   default void register(IBindable bindable) {
      this.register(bindable, NullKey.INSTANCE);
   }

   void setBind(String str, IKey key);

   Object2ObjectMap<IBindable, IKey> getBindRegistry();

   IKey createMouseKey(int n);

   IKey getBind(IBindable bindable);

   IKey createKeyboardKey(int n);

   IKey parseKey(String str);

   void setBind(IBindable bindable, IKey key);

   void unregister(IBindable bindable);
}
