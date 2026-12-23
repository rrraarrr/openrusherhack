package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.setting.DurabilityHudColorSetting;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.ShortListHudElement;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class DurabilityHud extends ShortListHudElement {
   private final ColorSetting colorSetting;
   private final DecimalFormat decimalFormat;
   private final BooleanSetting shorten = new BooleanSetting("Shorten", false);
   private final BooleanSetting percentage = new BooleanSetting("Percentage", false);
   private final BooleanSetting colon = new BooleanSetting("Colon", true);
   private final BooleanSetting offhand = new BooleanSetting("Offhand", false);
   private final BooleanSetting label = new BooleanSetting("Label", true);

   private String formatDurability(ItemStack stack) {
      if (!stack.isDamageableItem()) {
         return "N/A";
      } else {
         return this.percentage.getValue()
            ? this.decimalFormat.format(ItemUtils.getDurability(stack) * 100.0F) + "%"
            : String.valueOf(stack.getMaxDamage() - stack.getDamageValue());
      }
   }

   public DurabilityHud() {
      super("Durability");
      this.colorSetting = new DurabilityHudColorSetting(this, "Color", new Color(0, 100, 255)).setVisibility(() -> !RusherHackAPI.getHudManager().isThemeColorSynced()).setAlphaAllowed(false);
      this.decimalFormat = new DecimalFormat("#.#");
      this.setDescription("The durability of the item being held");
      this.label.addSubSettings(this.colorSetting, this.colon, this.shorten);
      this.registerSettings(this.label, this.percentage, this.offhand);
      super.axis.setVisibility(this.offhand::getValue);
      this.shorten.setVisibility(this.offhand::getValue);
   }

   @Override
   public Component[] getComponents() {
      ArrayList list = new ArrayList();
      Style style = Style.EMPTY.withColor(this.colorSetting.getValueRGB());
      String str = this.colon.getValue() ? ": " : " ";
      ItemStack stack = Globals.mc.player.getMainHandItem();
      ItemStack stack2 = Globals.mc.player.getOffhandItem();
      MutableComponent component = Component.empty();
      if ((Boolean)this.label.getValue()) {
         String str2 = this.offhand.getValue() ? (this.shorten.getValue() ? "Main" : "Mainhand") : this.getDisplayName();
         component.append(Component.literal(str2 + str).withStyle(style));
      }

      list.add(component.append(this.formatDurability(stack)));
      if ((Boolean)this.offhand.getValue()) {
         MutableComponent component2 = Component.empty();
         if ((Boolean)this.label.getValue()) {
            String str3 = this.shorten.getValue() ? "Off" : "Offhand";
            component2.append(Component.literal(str3 + str).withStyle(style));
         }

         list.add(component2.append(this.formatDurability(stack2)));
      }

      return (Component[])list.toArray(new Component[0]);
   }
}
