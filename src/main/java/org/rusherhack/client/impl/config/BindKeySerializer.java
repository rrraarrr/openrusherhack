package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.manager.BindManager;

public final class BindKeySerializer extends BindConfigSection {
   public BindKeySerializer(BindManager bindManager) {
      super(bindManager);
   }

   @Override
   public boolean matchesBind(String str) {
      if (!str.toLowerCase().startsWith("feature_module_toggle_") && !str.toLowerCase().startsWith("macro_")) {
         return true;
      } else {
         return false;
      }
   }
}
