package org.rusherhack.client.impl.gui.panel;
import org.rusherhack.client.impl.gui.setting.BindSettingRow;
import org.rusherhack.client.impl.gui.setting.BooleanSettingRow;
import org.rusherhack.client.impl.gui.setting.ColorSettingRow;
import org.rusherhack.client.impl.gui.setting.EnumSettingRow;
import org.rusherhack.client.impl.gui.setting.ListSettingRow;
import org.rusherhack.client.impl.gui.setting.NumberSliderItem;
import org.rusherhack.client.impl.gui.setting.SettingRowBase;
import org.rusherhack.client.impl.gui.setting.StringSettingRow;

import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.feature.IFeatureConfigurable;
import org.rusherhack.core.interfaces.IHideable;
import org.rusherhack.core.interfaces.IToggleable;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.ListSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.OptionSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public abstract class FeaturePanelItemBase extends SettingPanelItemBase {
   private final IFeature feature;

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      IFeature feature2;
      if (this.isHeaderHovered(d, d2) && n == 0 && (feature2 = this.getFeature()) instanceof IToggleable) {
         ((IToggleable)feature2).toggle();
         return true;
      } else {
         return super.mouseClicked(d, d2, n);
      }
   }

   @Override
   public boolean showValueText() {
      IFeature feature2 = this.feature;
      if (this.feature instanceof IToggleable) {
         return ((IToggleable)feature2).isToggled();
      }

      return true;
   }

   public FeaturePanelItemBase(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, IFeature feature2) {
      super(panelBase, classicPanelItem);
      this.feature = feature2;
      if (feature2 instanceof IFeatureConfigurable featureConfigurable) {
         this.addSettingItems(featureConfigurable.getSettings());
      }
   }

   @Override
   public boolean isVisible() {
      IFeature feature2 = this.feature;
      if (this.feature instanceof IHideable && ((IHideable)feature2).isHidden()) {
         return false;
      }

      return true;
   }

   public FeaturePanelItemBase(PanelBase<?> panelBase, IFeature feature2) {
      this(panelBase, null, feature2);
   }

   public IFeature getFeature() {
      return this.feature;
   }

   @Override
   public String getLabelText() {
      return this.feature.getDisplayName();
   }

   public void addSettingItems(List<Setting<?>> list) {
      PanelBase panelBase = this.getPanel();
      Iterator it = list.iterator();

      while (it.hasNext()) {
         Setting setting;
         Setting setting2;
         if ((setting = (Setting)it.next()) instanceof BooleanSetting) {
            BooleanSetting setting3 = (BooleanSetting)setting;
            setting2 = setting;
            this.addSubItem(new BooleanSettingRow(panelBase, this, setting3));
         } else if (setting instanceof NumberSetting setting4) {
            setting2 = setting;
            this.addSubItem(new NumberSliderItem(panelBase, this, setting4));
         } else if (setting instanceof EnumSetting setting5) {
            setting2 = setting;
            this.addSubItem(new EnumSettingRow(panelBase, this, setting5));
         } else {
            label45: {
               if (setting instanceof StringSetting) {
                  StringSetting setting6;
                  if (!(setting6 = (StringSetting)setting).getOptions().isEmpty()) {
                     this.addSubItem(new EnumSettingRow(panelBase, this, setting6));
                     setting2 = setting;
                     break label45;
                  }

                  this.addSubItem(new StringSettingRow(panelBase, this, setting6));
               }

               setting2 = setting;
            }
         }

         if (setting2 instanceof OptionSetting) {
            OptionSetting optionSetting = (OptionSetting)setting;
            this.addSubItem(new EnumSettingRow(panelBase, this, optionSetting));
         } else if (setting instanceof ColorSetting colorSetting) {
            this.addSubItem(new ColorSettingRow(panelBase, this, colorSetting));
         } else if (setting instanceof BindSetting bindSetting) {
            this.addSubItem(new BindSettingRow(panelBase, this, bindSetting));
         } else {
            ListSetting listSetting;
            if (setting instanceof ListSetting && (listSetting = (ListSetting)setting).getPossibleElements() != null) {
               this.addSubItem(new ListSettingRow(panelBase, this, listSetting));
            } else if (setting instanceof NullSetting nullSetting) {
               this.addSubItem(new SettingRowBase<>(panelBase, this, nullSetting));
            }
         }
      }
   }
}
