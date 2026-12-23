package org.rusherhack.client.impl.gui.setting;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;
import org.rusherhack.client.impl.gui.panel.ClassicTheme;

import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.interfaces.IHideable;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.OptionSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class EnumOptionItem extends ClassicPanelItem {
   public final EnumSettingRow enumSettingRow;
   private String[] strings;

   private String getFilterText() {
      String str = "";
      StringSettingRow stringSettingRow = this.enumSettingRow.stringSettingRow;
      if (this.enumSettingRow.stringSettingRow != null) {
         str = stringSettingRow.isEditing() ? stringSettingRow.getInputBuffer() : ((StringSetting)stringSettingRow.getSetting()).getDisplayValue();
      }

      return str;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHeaderHovered(d, d2)) {
         double d3 = this.getPanel().getFontRenderer().getFontHeight() + 1.0;
         double d4 = 0.0;
         String[] strings2 = this.strings;
         int n2 = this.strings.length;

         for (int i = 0; i < n2; ) {
            String str = strings2[i];
            if (d2 >= this.getY() + d4 && d2 <= this.getY() + d4 + d3) {
               EnumSettingRow.getSettingForParse(this.enumSettingRow).parseValue(str, true);
               return true;
            }

            i++;
            d4 += d3;
         }
      }

      return super.mouseClicked(d, d2, n);
   }

   public EnumOptionItem(EnumSettingRow enumSettingRow2, PanelBase panelBase, ClassicPanelItem classicPanelItem) {
      super(panelBase, classicPanelItem);
      this.enumSettingRow = enumSettingRow2;
      this.strings = new String[0];
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      this.strings = this.getFilteredOptions(this.getFilterText());
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      String str = this.enumSettingRow.getValueText();
      renderer.drawRectangle(0.0, 0.0, this.getWidth() + 20.0, this.getHeight(false), 855638016);
      double d3 = font.getFontHeight() + 1.0;
      int n = ClassicTheme.INSTANCE.getPrimaryColor().getRGB();
      double d4 = 0.0;
      String[] strings2 = this.strings;
      int n2 = this.strings.length;

      for (int i = 0; i < n2; i++) {
         String str2 = strings2[i];
         if (this.getY() + d4 + d3 < this.getPanel().getY()) {
            d4 += d3;
         } else {
            if (this.getY() + d4 > this.getPanel().getY() + this.getPanel().getHeight()) {
               return;
            }

            if (str2.equals(str)) {
               renderer.drawRectangle(0.0, d4 + 1.0, this.getWidth(), d3, n);
            }

            font.drawString(str2, 2.0, d4 + 2.0, -1);
            d4 += d3;
         }
      }
   }

   @Override
   public double getHeight(boolean flag) {
      double d = this.getPanel().getFontRenderer().getFontHeight() + 1.0;
      return this.strings.length * d + 3.0;
   }

   public String[] getFilteredOptions(String str) {
      Setting setting;
      if ((setting = EnumSettingRow.getSettingForEnum(this.enumSettingRow)) instanceof EnumSetting) {
         EnumSetting setting2 = (EnumSetting)setting;
         return setting2.getOptions(true);
      }

      Setting setting3;
      if ((setting3 = EnumSettingRow.getSettingForString(this.enumSettingRow)) instanceof StringSetting) {
         return ((StringSetting)setting3).getOptions().stream().filter(a -> {
            String str2 = a;
            String str3 = str;
            return str2.toLowerCase().contains(str3.toLowerCase());
         }).toArray(String[]::new);
      }

      Setting setting4;
      return (setting4 = EnumSettingRow.getSettingForOption(this.enumSettingRow)) instanceof OptionSetting
         ? (String[])((OptionSetting)setting4).getOptions().stream().filter(a2 -> a2 instanceof INamed).filter(a3 -> {
            if (a3 instanceof IHideable && ((IHideable)a3).isHidden()) {
               return false;
            }

            return true;
         }).map(a4 -> ((INamed)a4).getDisplayName()).filter(a5 -> {
            String str4 = (String)a5;
            String str5 = str;
            return str4.toLowerCase().contains(str5.toLowerCase());
         }).toArray(String[]::new)
         : null;
   }
}