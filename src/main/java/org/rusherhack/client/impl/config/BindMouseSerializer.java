package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.manager.BindManager;

public final class BindMouseSerializer extends BindConfigSection {
   public BindMouseSerializer(BindManager bindManager) {
      super(bindManager);
   }

   @Override
   public boolean matchesBind(String str) {
      return str.toLowerCase().startsWith("feature_module_toggle_");
   }
}
