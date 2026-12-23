package org.rusherhack.client.impl.hud;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class NameHud extends TextHudElement {
   private final BooleanSetting detectProxy = new BooleanSetting("Detect Proxy", "Show the name of the proxy account", false);
   private final BooleanSetting showBoth = new BooleanSetting("Show both", false).setVisibility(this.detectProxy::getValue);

   public NameHud() {
      super("Name");
      this.setDescription("Show the player name");
      this.detectProxy.addSubSettings(new Setting[]{this.showBoth});
      this.registerSettings(new Setting[]{this.detectProxy});
   }

   @Override
   public String getText() {
      String name = Globals.mc.getUser().getName();
      if ((Boolean)this.detectProxy.getValue() && Globals.mc.getConnection() != null) {
         String str = Globals.mc.getConnection().getLocalGameProfile().name();
         if (name.equals(str)) {
            return name;
         } else if ((Boolean)this.showBoth.getValue()) {
            Object[] args = new Object[]{name, null};
            args[1] = str;
            return String.format("%s (%s)", args);
         } else {
            return str + "*";
         }
      } else {
         return name;
      }
   }
}
