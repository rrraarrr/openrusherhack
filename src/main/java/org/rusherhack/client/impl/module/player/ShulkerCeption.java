package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;

public final class ShulkerCeption extends ToggleableModule {
   public static ShulkerCeption INSTANCE;

   public ShulkerCeption() {
      super("ShulkerCeption", "Allows you to place shulkers inside of other shulkers in singleplayer", ModuleCategory.PLAYER);
      INSTANCE = this;
   }
}
