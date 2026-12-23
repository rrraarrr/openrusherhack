package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;

public final class LiquidInteract extends ToggleableModule {
   public static LiquidInteract INSTANCE;

   public LiquidInteract() {
      super("LiquidInteract", "Place blocks on top of water", ModuleCategory.WORLD);
      INSTANCE = this;
   }
}
