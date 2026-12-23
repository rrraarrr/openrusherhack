package org.rusherhack.client.impl.hud;
import net.minecraft.core.BlockPos;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.client.api.utils.WorldUtils;

public final class WeatherHud extends TextHudElement {
   @Override
   public String getText() {
      String str = "Clear";
      if (WorldUtils.isThundering()) {
         return "Thundering";
      }

      if (WorldUtils.isRaining()) {
         BlockPos pos = Globals.mc.player.blockPosition();
         str = Globals.mc.level.getBiome(pos).value().warmEnoughToRain(pos, Globals.mc.level.getSeaLevel()) ? "Raining" : "Snowing";
      }

      return str;
   }

   public WeatherHud() {
      super("Weather");
   }
}
