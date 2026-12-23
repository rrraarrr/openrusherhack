package org.rusherhack.client.impl.hud;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.hud.TextHudElement;

public final class ServerBrandHud extends TextHudElement {
   public ServerBrandHud() {
      super("ServerBrand");
   }

   @Override
   public String getLabel() {
      return "Brand";
   }

   @Override
   public String getText() {
      return Globals.mc.getCurrentServer() != null ? Globals.mc.getConnection().serverBrand() : "Vanilla";
   }
}
