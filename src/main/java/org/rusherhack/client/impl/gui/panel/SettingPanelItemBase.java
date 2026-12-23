package org.rusherhack.client.impl.gui.panel;

import java.awt.Color;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.animation.Easing;
import org.rusherhack.core.utils.ColorUtils;

public abstract class SettingPanelItemBase extends ExpandablePanelItem {
   public final Animation x = new Animation();
   private static final long t = 400L;

   @Override
   public Color getItemColor(boolean flag) {
      if (this.showValueText()) {
         return super.getItemColor(flag);
      } else {
         return flag ? ClassicPanelItem.color : ClassicPanelItem.color2;
      }
   }

   public boolean drawBackground() {
      return true;
   }

   public void flashError() {
      this.x.setTween(Easing.SINE_PULSE).restart().setDuration(t).setDirection(false).play();
   }

   @Override
   public int getBackgroundColor(double d, double d2) {
      return this.x.isPlaying() ? ColorUtils.interpolateColor(new Color(0, 0, 0, 0).getRGB(), Color.RED.getRGB(), this.x.get()) : super.getBackgroundColor(d, d2);
   }

   public abstract boolean showValueText();

   public SettingPanelItemBase(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem) {
      super(panelBase, classicPanelItem);
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      this.x.get();
      if (!this.x.isPlaying()) {
      }

      if (this.drawBackground()) {
         IRenderer2D renderer = this.getPanel().getRenderer();
         int n = this.backgroundColor = this.getBackgroundColor(d, d2);
         renderer.drawRectangle(0.0, 0.0, this.getWidth(), this.getHeight(false), n);
      }

      super.render(context, d, d2);
   }
}
