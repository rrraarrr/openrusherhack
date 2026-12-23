package org.rusherhack.client.impl.hud;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class IPHud extends TextHudElement {
   private final BooleanSetting port = new BooleanSetting("Port", true);

   @Override
   public String getText() {
      String str = Globals.mc.getCurrentServer() != null ? Globals.mc.getCurrentServer().ip : "Singleplayer";
      if (str.contains(":") && !(Boolean)this.port.getValue()) {
         str = str.substring(0, str.lastIndexOf(":"));
      }

      return str;
   }

   public IPHud() {
      super("IP");
      this.setDescription("The IP address of the server");
      this.registerSettings(new Setting[]{this.port});
   }
}
