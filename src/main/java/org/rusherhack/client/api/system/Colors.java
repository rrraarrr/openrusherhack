package org.rusherhack.client.api.system;

import java.awt.Color;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.rusherhack.client.api.setting.ColorSetting;

public interface Colors {
   ColorSetting primaryColor();

   int getRainbowColor(ColorSetting colorSetting, int n);

   Color getBlockEntityColor(BlockEntity blockEntity, Colors$ColorMode colorMode);

   Color getEntityColor(Entity entity, Colors$ColorMode colorMode);
}
