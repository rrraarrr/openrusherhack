package org.rusherhack.client.impl.gui.setting;
import org.rusherhack.client.impl.gui.colorpicker.ColorPickerPopup;
import org.rusherhack.client.impl.gui.colorpicker.ColorPreviewItem;
import org.rusherhack.client.impl.gui.colorpicker.ColorSettingPanel;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;

import java.awt.Color;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.utils.ColorUtils;

public final class ColorSettingRow extends SettingRowBase<ColorSetting> {
   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (n == 0 && !this.getVisibleSubItems().isEmpty() && this.isHeaderHovered(d, d2)) {
         n = 1;
      }

      return super.mouseClicked(d, d2, n);
   }

   @Override
   public boolean drawBackground() {
      return super.drawBackground();
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getPanel().getRenderer();
      this.getPanel().getFontRenderer();
      this.backgroundColor = this.getBackgroundColor(d, d2);
      super.render(context, d, d2);
      renderer.drawOutlinedRectangle(
         this.getWidth() - 22.0, 2.0, 8.0, 8.0, 1.0F, ColorUtils.transparency(((ColorSetting)this.setting).getValue().getRGB(), 1.0F), Color.BLACK.getRGB()
      );
   }

   public ColorSettingRow(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, ColorSetting colorSetting) {
      super(panelBase, classicPanelItem, colorSetting);
      this.addSubItem(new ColorPickerPopup(panelBase, this, colorSetting));
      if (colorSetting.isThemeSyncAllowed()) {
         this.addSubItem(new ColorPreviewItem(panelBase, this, colorSetting));
      }

      if (colorSetting.isRainbowAllowed()) {
         this.addSubItem(new ColorSettingPanel(panelBase, this, colorSetting));
      }
   }
}
