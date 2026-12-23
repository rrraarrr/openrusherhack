package org.rusherhack.client.impl.gui.panel;

import java.awt.Color;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.Timer;

public abstract class ExpandablePanelItem extends ClassicPanelItem {
   public final Timer timer;
   public int backgroundColor = 0;

   public ExpandablePanelItem(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem) {
      super(panelBase, classicPanelItem);
      this.timer = new Timer();
   }

   public Color getItemColor(boolean flag) {
      Color color = ClassicTheme.INSTANCE.getPrimaryColor();
      return flag ? color.darker() : color;
   }

   public int getBackgroundColor(double d, double d2) {
      int n = this.getItemColor(this.isHeaderHovered(d, d2)).getRGB();
      return ColorUtils.interpolateColor(this.backgroundColor, n, 0.3F);
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      super.render(context, d, d2);
      this.renderLabel(d, d2);
   }

   public void renderLabel(double d, double d2) {
      this.getPanel().getFontRenderer().drawString(this.getLabelText(), 2.0, 2.0, -1);
   }

   public abstract String getLabelText();
}
