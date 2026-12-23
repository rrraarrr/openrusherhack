package org.rusherhack.client.impl.gui.setting;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;
import org.rusherhack.client.impl.module.render.Search;

import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.OptionSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class EnumSettingRow extends SettingRowBase {
   StringSettingRow stringSettingRow = null;

   @Override
   public String getValueText() {
      return super.setting.getDisplayValue();
   }

   public EnumSettingRow(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, StringSetting setting) {
      this(panelBase, classicPanelItem, setting, true);

   }

   public EnumSettingRow(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, Setting setting, boolean flag) {
      super(panelBase, classicPanelItem, setting);
      if (flag) {
         StringSetting setting2 = new StringSetting("Search:", "");
         this.stringSettingRow = new StringSettingRow(super.panel, this, setting2);
         this.addSubItem(this.stringSettingRow);
      }

      this.addSubItem(new EnumOptionItem(this, super.panel, this));
   }

   public static Setting getSettingForEnum(EnumSettingRow enumSettingRow) {
      return enumSettingRow.setting;
   }

   public static Setting getSettingForString(EnumSettingRow enumSettingRow) {
      return enumSettingRow.setting;
   }

   public EnumSettingRow(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, EnumSetting<?> setting) {
      this(panelBase, classicPanelItem, setting, false);
   }

   public EnumSettingRow(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, OptionSetting optionSetting) {
      this(panelBase, classicPanelItem, optionSetting, true);

   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      this.getPanel().getRenderer();
      this.getPanel().getFontRenderer();
      super.backgroundColor = this.getBackgroundColor(d, d2);
      super.render(context, d, d2);
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHeaderHovered(d, d2)) {
         switch (n) {
            case 0:
               if (super.setting instanceof EnumSetting) {
                  ((EnumSetting)super.setting).increment();
                  return true;
               }
            case 1:
               if (super.setting instanceof EnumSetting) {
                  ((EnumSetting)super.setting).decrement();
                  return true;
               }
            default:
               if (n <= 2) {
                  boolean flag = !this.isOpened();

                  this.setOpened(flag);
                  return true;
               }
         }
      }

      return super.mouseClicked(d, d2, n);
   }

   public static Setting getSettingForOption(EnumSettingRow enumSettingRow) {
      return enumSettingRow.setting;
   }

   public static Setting getSettingForParse(EnumSettingRow enumSettingRow) {
      return enumSettingRow.setting;
   }

   @Override
   public void drawExpandIndicator(IFontRenderer font) {
   }
}
