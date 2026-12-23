package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.api.feature.hud.TextHudElement;

public final class PlayerCountHud extends TextHudElement {
   @Override
   public String getLabel() {
      return "Players";
   }

   @Override
   public String getText() {
      return String.valueOf(ServerState.serverState.getOnlinePlayers().size());
   }

   public PlayerCountHud() {
      super("PlayerCount");
      this.setDescription("Counts the number of players online");
   }
}
