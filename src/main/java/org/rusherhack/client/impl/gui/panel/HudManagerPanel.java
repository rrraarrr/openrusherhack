package org.rusherhack.client.impl.gui.panel;

import org.rusherhack.client.api.ui.panel.PanelHandlerBase;

public final class HudManagerPanel extends ClassicPanel {
   public final HudManagerPanelHandler hudManagerPanelHandler;

   public HudManagerPanel(HudManagerPanelHandler hudManagerPanelHandler2, PanelHandlerBase panelHandlerBase, String str) {
      super(panelHandlerBase, str);
      this.hudManagerPanelHandler = hudManagerPanelHandler2;
   }

   @Override
   public boolean isHovered(double d, double d2) {
      if (this.hudManagerPanelHandler.hudEditorHandler.elementBase == this && super.isHovered(d, d2)) {
         return true;
      } else {
         return false;
      }
   }
}
