package org.rusherhack.client.impl.hud;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.hud.TextHudElement;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;
import org.rusherhack.core.utils.MathUtils;

public final class TimeHud extends TextHudElement {
   private final StringSetting custom = new StringSetting("Custom", "h:mm:ss a").setNameVisible(false).setVisibility(() -> this.format.getValue().equals(TimeHudFormat.CUSTOM));
   private final EnumSetting<TimeHudMode> mode = new EnumSetting<>("Mode", TimeHudMode.REAL_LIFE);
   private final BooleanSetting seconds = new BooleanSetting("Seconds", true).setVisibility(() -> !this.format.getValue().equals(TimeHudFormat.CUSTOM));
   private final EnumSetting<TimeHudFormat> format = new EnumSetting<>("Format", TimeHudFormat.TWELVE);
   private final BooleanSetting aMPM = new BooleanSetting("AM/PM", true).setVisibility(() -> !this.format.getValue().equals(TimeHudFormat.CUSTOM) && this.format.getValue().equals(TimeHudFormat.TWELVE));

   public TimeHud() {
      super("Time");
      this.setDescription("Shows the time; in-game or IRL");
      this.registerSettings(this.mode, this.format, this.custom, this.seconds, this.aMPM);
   }

   @Override
   public String getText() {

      String str = switch ((TimeHudFormat)this.format.getValue()) {
         case TWELVE -> {
            yield "h:mm";
         }
         case TWENTY_FOUR -> "H:mm";
         case CUSTOM -> (String)this.custom.getValue();
      };
      if (!this.format.getValue().equals(TimeHudFormat.CUSTOM)) {
         if ((Boolean)this.seconds.getValue()) {
            str = str + ":ss";
         }

         if ((Boolean)this.aMPM.getValue() && this.format.getValue().equals(TimeHudFormat.TWELVE)) {
            str = str + " a";
         }
      }

      return (this.mode.getValue() == TimeHudMode.REAL_LIFE
            ? LocalTime.now()
            : LocalTime.ofNanoOfDay(MathUtils.clamp((Globals.mc.level.getDayTime() + 6000L) % 24000L * 60L * 60L * 1000000L, 0L, 86399999999999L)))
         .format(DateTimeFormatter.ofPattern(str));
   }
}
