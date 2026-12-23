package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.setting.HungerHudColorSetting;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.ShortListHudElement;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class HungerHud extends ShortListHudElement {
   private final DecimalFormat decimalFormat;
   private final BooleanSetting label = new BooleanSetting("Label", true);
   private final ColorSetting colorSetting;
   private final BooleanSetting saturation = new BooleanSetting("Saturation", true);
   private final BooleanSetting colon = new BooleanSetting("Colon", true);

   @Override
   public Component[] getComponents() {
      ArrayList list = new ArrayList();
      Style style = Style.EMPTY.withColor(this.colorSetting.getValueRGB());
      String str = this.colon.getValue() ? ": " : " ";
      MutableComponent component = Component.empty();
      if ((Boolean)this.label.getValue()) {
         component.append(Component.literal("Hunger" + str).withStyle(style));
      }

      list.add(component.append(String.valueOf(Globals.mc.player.getFoodData().getFoodLevel())));
      if ((Boolean)this.saturation.getValue()) {
         MutableComponent component2 = Component.empty();
         if ((Boolean)this.label.getValue()) {
            component2.append(Component.literal("Saturation" + str).withStyle(style));
         }

         list.add(component2.append(this.decimalFormat.format(Globals.mc.player.getFoodData().getSaturationLevel())));
      }

      return (Component[])list.toArray(new Component[0]);
   }

   public HungerHud() {
      super("Hunger");
      this.colorSetting = new HungerHudColorSetting(this, "Color", new Color(0, 100, 255)).setVisibility(() -> !RusherHackAPI.getHudManager().isThemeColorSynced()).setAlphaAllowed(false);
      this.decimalFormat = new DecimalFormat("#.#");
      this.setDescription("The player's current hunger and saturation levels");
      this.label.addSubSettings(this.colorSetting, this.colon);
      this.registerSettings(this.label, this.saturation);
   }
}
