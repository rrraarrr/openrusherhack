package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.setting.DirectionHudColorSetting;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.ShortListHudElement;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class DirectionHud extends ShortListHudElement {
   private final BooleanSetting pitch = new BooleanSetting("Pitch", true);
   private final DecimalFormat decimalFormat;
   private final BooleanSetting label = new BooleanSetting("Label", true);
   private final BooleanSetting facing = new BooleanSetting("Facing", true);
   private final BooleanSetting yaw = new BooleanSetting("Yaw", true);
   private final ColorSetting colorSetting;
   private final BooleanSetting colon = new BooleanSetting("Colon", true);

   public DirectionHud() {
      super("Direction");
      this.colorSetting = new DirectionHudColorSetting(this, "Color", new Color(0, 100, 255)).setVisibility(() -> !RusherHackAPI.getHudManager().isThemeColorSynced()).setAlphaAllowed(false);
      this.decimalFormat = new DecimalFormat("0.0");
      this.setDescription("The direction the player is looking");
      this.label.addSubSettings(this.colorSetting, this.colon);
      this.registerSettings(this.label, this.yaw, this.pitch, this.facing);
   }

   private String getAxisDirection() {
      switch (Mth.floor(Globals.mc.player.getYRot() * 8.0F / 360.0F + 0.5) & 7) {
         case 0:
            String str = "23";

            return "+Z";
         case 1:
            return "-X +Z";
         case 2:
            return "-X";
         case 3:
            return "-X -Z";
         case 4:
            return "-Z";
         case 5:
            return "+X -Z";
         case 6:
            return "+X";
         case 7:
            return "+X +Z";
         default:
            return "Invalid";
      }
   }

   private String getCardinalDirection() {
      switch (Mth.floor(Globals.mc.player.getYRot() * 8.0F / 360.0F + 0.5) & 7) {
         case 0:
            String str = "=";

            return "S";
         case 1:
            return "SW";
         case 2:
            return "W";
         case 3:
            return "NW";
         case 4:
            return "N";
         case 5:
            return "NE";
         case 6:
            return "E";
         case 7:
            return "SE";
         default:
            return "Invalid";
      }
   }

   @Override
   public Component[] getComponents() {
      ArrayList list = new ArrayList();
      Style style = Style.EMPTY.withColor(this.colorSetting.getValueRGB());
      String str = this.colon.getValue() ? ": " : " ";
      if ((Boolean)this.yaw.getValue()) {
         MutableComponent component = Component.empty();
         if ((Boolean)this.label.getValue()) {
            component.append(Component.literal("Yaw" + str).withStyle(style));
         }

         list.add(component.append(this.decimalFormat.format(Mth.wrapDegrees(Globals.mc.player.getYRot()))));
      }

      if ((Boolean)this.pitch.getValue()) {
         MutableComponent component2 = Component.empty();
         if ((Boolean)this.label.getValue()) {
            component2.append(Component.literal("Pitch" + str).withStyle(style));
         }

         list.add(component2.append(this.decimalFormat.format(Globals.mc.player.getXRot())));
      }

      if ((Boolean)this.facing.getValue()) {
         Object[] args = new Object[]{this.getCardinalDirection(), null};
         args[1] = this.getAxisDirection();
         list.add(Component.literal(String.format("%s [%s]", args)));
      }

      if (list.isEmpty()) {
         list.add(Component.literal("No Direction settings enabled"));
      }

      return (Component[])list.toArray(new Component[0]);
   }
}
