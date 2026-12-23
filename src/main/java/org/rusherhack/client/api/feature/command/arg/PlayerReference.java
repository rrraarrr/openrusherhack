package org.rusherhack.client.api.feature.command.arg;

import net.minecraft.client.multiplayer.PlayerInfo;
import org.jetbrains.annotations.Nullable;

public record PlayerReference(String text, @Nullable PlayerInfo playerInfo) {
   public String name() {
      return this.text;
   }

   @Nullable
   public PlayerInfo playerInfo() {
      return this.playerInfo;
   }
}
