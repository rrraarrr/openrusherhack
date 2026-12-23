package org.rusherhack.client.impl.hud;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.core.utils.StringUtils;

public final class BiomeHud extends TextHudElement {
   @Override
   public String getText() {
      String[] strings = ((String)Globals.mc
            .level
            .getBiome(Globals.mc.player.blockPosition())
            .unwrap()
            .map(a -> a.identifier().toString(), a2 -> "[unregistered " + a2 + "]"))
         .split(":");
      return StringUtils.toTitleCase(strings[1]);
   }

   public BiomeHud() {
      super("Biome");

      this.setDescription("The biome the player is currently in");
   }
}
