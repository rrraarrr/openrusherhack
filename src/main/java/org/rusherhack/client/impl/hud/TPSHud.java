package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class TPSHud extends TextHudElement {
   private final EnumSetting<TPSHudMode> mode = new EnumSetting<>("Mode", TPSHudMode.TICKS);
   private final BooleanSetting clamped = new BooleanSetting("Clamped", false);

   @Override
   public String getLabel() {
      return this.mode.getValue().equals(TPSHudMode.TICKS) ? "TPS" : "Tick-Length";
   }

   @Override
   public String getText() {
      float f = ServerState.serverState.getTPS((Boolean)this.clamped.getValue());
      if (this.mode.getValue().equals(TPSHudMode.TICKS)) {
         return String.format("%.2f", new Object[]{f});
      } else if (f > 0.0F) {
         return String.format("%.2fms", new Object[]{1000.0F / f});
      } else {
         return "null";
      }
   }

   public TPSHud() {
      super("TPS");
      this.setDescription("The number of ticks the server is processing per second");
      this.registerSettings(this.mode, this.clamped);
   }
}
