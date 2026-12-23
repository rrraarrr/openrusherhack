package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;

public final class PortalGui extends ToggleableModule {
   public static PortalGui INSTANCE;

   public PortalGui() {
      super("PortalGui", "Allows you to open guis like chat while in a portal", ModuleCategory.MISC);
      this.setDrawn(false);
      INSTANCE = this;
   }
}
