package org.rusherhack.client.impl.manager;

import java.util.HashMap;
import java.util.Iterator;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.system.IRusherHackRegistry;
import org.rusherhack.core.feature.IFeatureConfigurable;
import org.rusherhack.core.interfaces.IReferenceable;
import org.rusherhack.core.setting.Setting;

public final class RusherHackRegistry implements IRusherHackRegistry {
   private final HashMap<String, IReferenceable> hashMap = new HashMap<>();

   @Override
   public void register(IReferenceable referenceable) {
      this.hashMap.put(referenceable.getReferenceKey(), referenceable);
      if (referenceable instanceof IFeatureConfigurable) {
         for (Setting setting : ((IFeatureConfigurable)referenceable).getSettings()) {
            RusherHackClient.rusherHackClient.getRusherHackRegistry().register(setting);

            for (Iterator it = setting.getAllSubSettings().iterator(); it.hasNext(); ) {
               Setting setting2 = (Setting)it.next();
               RusherHackClient.rusherHackClient.getRusherHackRegistry().register(setting2);
            }
         }
      }
   }

   @Override
   public IReferenceable get(String str) {
      return this.hashMap.get(str);
   }
}
