package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.setting.PositionHudColorSetting;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.StringJoiner;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.HudElement$SnapPoint;
import org.rusherhack.client.api.feature.hud.ShortListHudElement;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class PositionHud extends ShortListHudElement {
   private final BooleanSetting colon = new BooleanSetting("Colon", true);
   private final EnumSetting<PositionHudInterdimensional> interdimensional = new EnumSetting<>("Interdimensional", PositionHudInterdimensional.SEPARATED);
   private final BooleanSetting comma = new BooleanSetting("Comma", false);
   private final BooleanSetting interdimensionalY = new BooleanSetting("InterdimensionalY", false).setVisibility(() -> !this.interdimensional.getValue().equals(PositionHudInterdimensional.OFF));
   public static PositionHud INSTANCE;
   private final DecimalFormat COMMA_DECIMALS_FORMAT;
   private final DecimalFormat COMMA_INT_FORMAT;
   private final DecimalFormat INT_FORMAT;
   private final DecimalFormat DECIMALS_FORMAT = new DecimalFormat("0.00");
   private final BooleanSetting decimals = new BooleanSetting("Decimals", true);
   private final ColorSetting colorSetting;
   private final BooleanSetting label = new BooleanSetting("Label", true);

   @Override
   public Component[] getComponents() {
      Style style = Style.EMPTY.withColor(this.colorSetting.getValueRGB());
      DecimalFormat decimalFormat = this.decimals.getValue()
         ? (this.comma.getValue() ? this.COMMA_DECIMALS_FORMAT : this.DECIMALS_FORMAT)
         : (this.comma.getValue() ? this.COMMA_INT_FORMAT : this.INT_FORMAT);
      MutableComponent component = Component.empty();
      MutableComponent component2 = Component.empty();
      MutableComponent component3 = Component.empty();
      MutableComponent component4 = Component.empty();
      MutableComponent component5 = Component.empty();
      MutableComponent component6 = Component.empty();
      if ((Boolean)this.label.getValue()) {
         boolean flag;
         component = Component.literal((flag = (Boolean)this.colon.getValue()) ? "X: " : "X ").withStyle(style);
         component2 = Component.literal(flag ? "Y: " : "Y ").withStyle(style);
         component3 = Component.literal(flag ? "Z: " : "Z ").withStyle(style);
         component4.append(component);
         component5.append(component2);
         component6.append(component3);
      }

      double x = Globals.mc.getCameraEntity().getX();
      double y = Globals.mc.getCameraEntity().getY();
      double z = Globals.mc.getCameraEntity().getZ();
      String str = decimalFormat.format(x);
      String str2 = decimalFormat.format(y);
      String str3 = decimalFormat.format(z);
      component4.append(str);
      component5.append(str2);
      component6.append(str3);
      Dimension dimension = Dimension.getLoaded();
      String str4 = decimalFormat.format(dimension.isNether() ? x * 8.0 : x / 8.0);
      String str5 = decimalFormat.format(dimension.isNether() ? z * 8.0 : z / 8.0);
      MutableComponent component7 = Component.empty().append(component).append(str4).append(ShortListHudElement.COMMA_SEPARATOR_COMPONENT);
      if ((Boolean)this.interdimensionalY.getValue()) {
         component7.append(component2).append(str2).append(ShortListHudElement.COMMA_SEPARATOR_COMPONENT);
      }

      component7.append(component3).append(str5);
      boolean flag2 = !dimension.isEnd();

      if (this.interdimensional.getValue().equals(PositionHudInterdimensional.SEPARATED) && flag2) {
         component4.append(String.format(" (%s)", new Object[]{str4}));
         component6.append(String.format(" (%s)", new Object[]{str5}));
         if ((Boolean)this.interdimensionalY.getValue()) {
            component5.append(String.format(" (%s)", new Object[]{str2}));
         }
      }

      ArrayList list = new ArrayList();
      switch ((PositionHudInterdimensional)this.interdimensional.getValue()) {
         case COMBINED:
            list.add(component4);
            list.add(component5);
            list.add(component6);
            if (flag2) {
               list.add(Component.literal("[").append(component7).append(Component.literal("]")));
               return (Component[])list.toArray(new Component[0]);
            }
            break;
         case DIFFERENTIATE:
            MutableComponent component8 = Component.empty()
               .append(Component.literal("XYZ: ").withStyle(style))
               .append(component4)
               .append(Component.literal(", "))
               .append(component5)
               .append(Component.literal(", "))
               .append(component6);
            list.add(component8);
            if (flag2) {
               String str6 = dimension.isOverworld() ? "Nether: " : "Overworld: ";
               MutableComponent component9 = Component.empty().append(Component.literal(str6).withStyle(style)).append(component7);
               list.add(component9);
            }
            break;
         default:
            list.add(component4);
            list.add(component5);
            list.add(component6);
      }

      return (Component[])list.toArray(new Component[0]);
   }

   public String getFormattedPosition() {
      StringJoiner joiner = new StringJoiner(", ");
      Component[] components;
      int n = (components = this.getComponents()).length;

      for (int i = 0; i < n; ) {
         Component component = components[i];
         i++;
         joiner.add(ChatUtils.stripFormatting(component.getString()));
      }

      return joiner.toString();
   }

   public PositionHud() {
      super("Position");
      this.COMMA_DECIMALS_FORMAT = new DecimalFormat("###,###,##0.00");
      this.INT_FORMAT = new DecimalFormat("#");
      this.COMMA_INT_FORMAT = new DecimalFormat("###,###,##0");
      this.colorSetting = new PositionHudColorSetting(this, "Color", new Color(0, 100, 255)).setVisibility(() -> !RusherHackAPI.getHudManager().isThemeColorSynced()).setAlphaAllowed(false);
      this.setDescription("The player's current coordinates");
      INSTANCE = this;
      this.setToggled(true);
      this.setSnapPoint(HudElement$SnapPoint.BOTTOM_LEFT);
      this.label.addSubSettings(this.colon, this.colorSetting);
      this.registerSettings(this.interdimensional, this.interdimensionalY, this.label, this.comma, this.decimals);
   }
}
