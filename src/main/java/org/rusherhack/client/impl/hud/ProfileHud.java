package org.rusherhack.client.impl.hud;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.hud.TextHudElement;

public final class ProfileHud extends TextHudElement {
   @Override
   public String getText() {
      return RusherHackClient.rusherHackClient.getModuleManager().getConfigName();
   }

   public ProfileHud() {
      super("Profile");

      this.setDescription("Selected config profile");
   }
}
