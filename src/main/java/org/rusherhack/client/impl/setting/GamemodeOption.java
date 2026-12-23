package org.rusherhack.client.impl.setting;

import net.minecraft.world.level.GameType;

public enum GamemodeOption {
   SURVIVAL(GameType.SURVIVAL),
   CREATIVE(GameType.CREATIVE),
   SPECTATOR(GameType.SPECTATOR),
   ADVENTURE(GameType.ADVENTURE);

   public final GameType gameType;
   private static final GamemodeOption[] $VALUES = $values();

   static {
   }

   private static GamemodeOption[] $values() {
      GamemodeOption[] gamemodeOptions = new GamemodeOption[]{SURVIVAL, null, null, null};
      gamemodeOptions[1] = CREATIVE;
      gamemodeOptions[2] = SPECTATOR;
      gamemodeOptions[3] = ADVENTURE;
      return gamemodeOptions;
   }

   GamemodeOption(GameType gameType2) {
      this.gameType = gameType2;
   }
}
