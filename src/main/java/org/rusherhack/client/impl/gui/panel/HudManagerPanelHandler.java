package org.rusherhack.client.impl.gui.panel;

import com.mojang.blaze3d.platform.Window;
import java.util.Iterator;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.IHudElement;
import org.rusherhack.client.api.render.RenderContext;

public final class HudManagerPanelHandler extends ClassicPanelHandler {
   public final HudEditorHandler hudEditorHandler;
   final ClassicPanel classicPanel;

   @Override
   public void renderElements(RenderContext context, double d, double d2) {
      super.renderElements(context, d, d2);
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      if (this.classicPanel.getX() < 0.0) {
         this.classicPanel.setX(0.0);
      }

      if (this.classicPanel.getY() < 0.0) {
         this.classicPanel.setY(0.0);
      }

      Window window = Globals.mc.getWindow();
      float f = this.getScale();
      double d3 = this.classicPanel.getScaledWidth();
      if (this.classicPanel.getX() * f + d3 > window.getGuiScaledWidth()) {
         this.classicPanel.setX((window.getGuiScaledWidth() - d3) / f);
      }

      super.render(context, d, d2);
   }

   @Override
   public void initialize() {
      this.addPanel(this.classicPanel);
      RusherHackAPI.getRegistry().register(this.classicPanel);
      this.classicPanel.getItemList().clear();
      Iterator it = RusherHackClient.rusherHackClient.getHudManager().getElements().iterator();

      while (it.hasNext()) {
         IHudElement hudElement = (IHudElement)it.next();
         this.classicPanel.addItem(hudElement);
      }

      this.classicPanel.sort();
   }

   @Override
   public void setDefaultPositions() {
      this.classicPanel.setX(200.0);
      this.classicPanel.setY(50.0);
   }

   public HudManagerPanelHandler(HudEditorHandler hudEditorHandler2, ClassicTheme classicTheme) {
      super(classicTheme);
      this.hudEditorHandler = hudEditorHandler2;
      this.classicPanel = new HudManagerPanel(this, this, "Hud Elements");
   }
}
