package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;

public final class MultiTask extends ToggleableModule {
   public static MultiTask INSTANCE;

   public MultiTask() {
      super("MultiTask", "Allows you to interact while eating", ModuleCategory.PLAYER);
      INSTANCE = this;
   }
}
