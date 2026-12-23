package org.rusherhack.client.api.system;

import org.rusherhack.core.interfaces.IReferenceable;

public interface IRusherHackRegistry {
   IReferenceable get(String str);

   void register(IReferenceable referenceable);
}
