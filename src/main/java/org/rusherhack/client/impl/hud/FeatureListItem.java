package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.util.enums.FeatureListBracketsMode;
import org.rusherhack.client.impl.util.enums.FeatureListCaseMode;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.rusherhack.client.api.feature.hud.ListHudElement;
import org.rusherhack.client.api.feature.hud.ListHudElement$ListItem;
import org.rusherhack.client.api.feature.module.IModule;

public final class FeatureListItem extends ListHudElement$ListItem {
   final IModule module;
   public final FeatureListHud featureListHud;

   @Override
   public boolean shouldRemove() {
      if (!this.featureListHud.shouldDisplayModule(this.module)) {
         return true;
      } else {
         return false;
      }
   }

   public FeatureListItem(FeatureListHud featureListHud2, ListHudElement listHudElement, IModule module2) {
      super(featureListHud2, listHudElement);
      this.featureListHud = featureListHud2;
      this.module = module2;
   }

   private Component formatMetadata() {
      String str;
      if (!(str = this.module.getMetadata()).isEmpty() && this.featureListHud.metadata.getValue() != FeatureListBracketsMode.OFF) {
         String str2 = switch (this.featureListHud.caseSetting.getValue().ordinal()) {
            case 1 -> str.toLowerCase();
            case 2 -> str.toUpperCase();
            default -> str;
         };
         Style style = Style.EMPTY.withColor(ChatFormatting.GRAY);
         Style style2 = Style.EMPTY.withColor(this.featureListHud.colorSetting.getValueRGB());
         switch ((FeatureListBracketsMode)this.featureListHud.metadata.getValue()) {
            case BRACKETS:
               String str3 = "\u0015";
               MutableComponent component;
               (component = Component.literal(" ")).append(Component.literal("[").withStyle(style));
               component.append(Component.literal(str2).withStyle(style2));
               component.append(Component.literal("]").withStyle(style));
               return component;
            case NORMAL:
               return Component.literal(" " + str2).withStyle(style2);
            case OFF:
               return Component.empty();
            default:
               throw new MatchException(null, null);
         }
      } else {
         return Component.empty();
      }
   }

   @Override
   public Component getText() {
      String name = this.module.getName();

      String str = switch ((FeatureListCaseMode)this.featureListHud.caseSetting.getValue()) {
         case LOWER_CASE -> {
            yield name.toLowerCase();
         }
         case UPPER_CASE -> name.toUpperCase();
         default -> name;
      };
      return Component.literal(str).append(this.formatMetadata());
   }
}
