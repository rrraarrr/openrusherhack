package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.setting.FeatureListColorSetting;
import org.rusherhack.client.impl.util.enums.FeatureListBracketsMode;
import org.rusherhack.client.impl.util.enums.FeatureListCaseMode;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.HudElement$SnapPoint;
import org.rusherhack.client.api.feature.hud.ListHudElement;
import org.rusherhack.client.api.feature.hud.ListHudElement$ListItem;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class FeatureListHud extends ListHudElement {
   final EnumSetting<FeatureListCaseMode> caseSetting = new EnumSetting<>("Case", FeatureListCaseMode.NORMAL);
   public final EnumSetting<FeatureListBracketsMode> metadata = new EnumSetting<>("Metadata", FeatureListBracketsMode.BRACKETS);
   public final ColorSetting colorSetting = new FeatureListColorSetting(this, "MetadataColor", new Color(255, 255, 255)).setVisibility(() -> !RusherHackAPI.getHudManager().isThemeColorSynced() && this.metadata.getValue() != FeatureListBracketsMode.OFF).setAlphaAllowed(false);
   public static FeatureListHud INSTANCE;

   public FeatureListHud() {
      super("FeatureList");
      this.setDescription("Lists all of the enabled modules");
      INSTANCE = this;
      this.setToggled(true);
      this.setSnapPoint(HudElement$SnapPoint.TOP_RIGHT);
      this.registerSettings(this.caseSetting, this.metadata, this.colorSetting);
   }

   boolean shouldDisplayModule(IModule module) {
      ToggleableModule module2;
      if (module instanceof ToggleableModule && (module2 = (ToggleableModule)module).getCategory() != ModuleCategory.CLIENT && module2.isToggled() && module2.isDrawn()) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void tick() {
      super.tick();
      ArrayList<IModule> list;
      (list = new ArrayList<>(RusherHackClient.rusherHackClient.getModuleManager().getIModuleList())).removeIf(a -> {
         if (!this.shouldDisplayModule(a)) {
            return true;
         } else {
            return false;
         }
      });
      Iterator it = this.getMembers().iterator();

      while (it.hasNext()) {
         ListHudElement$ListItem listItem;
         if ((listItem = (ListHudElement$ListItem)it.next()) instanceof FeatureListItem) {
            FeatureListItem featureListItem = (FeatureListItem)listItem;
            list.remove(featureListItem.module);
         }
      }

      Iterator it2 = list.iterator();

      while (it2.hasNext()) {
         IModule module = (IModule)it2.next();
         this.add(new FeatureListItem(this, this, module));
      }
   }
}
