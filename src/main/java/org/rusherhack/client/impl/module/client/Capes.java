package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;

public final class Capes extends ToggleableModule {
   public Capes() {
      super("Capes", "Show rusherhack capes on other rusherhack players", ModuleCategory.CLIENT);
      this.setToggled(true);
   }
}
