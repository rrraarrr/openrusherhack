package org.rusherhack.client.impl.gui.dock;
import org.rusherhack.client.impl.gui.panel.ClassicPanel;
import org.rusherhack.client.impl.gui.panel.ClickGuiPanelHandler;
import org.rusherhack.client.impl.util.DockTextItem;

import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;

public final class ClickGuiCategoryDockItem extends DockTextItem {
   private ClassicPanel classicPanel = null;

   @Override
   public void onClick() {
      this.classicPanel.setVisible(this.classicPanel.isHidden());
      PanelHandlerBase panelHandlerBase;
      if ((panelHandlerBase = RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler()) instanceof ClickGuiPanelHandler) {
         ClickGuiPanelHandler clickGuiPanelHandler;
         (clickGuiPanelHandler = (ClickGuiPanelHandler)panelHandlerBase).moveElementToTop(this.classicPanel);
      }

      this.classicPanel.setOpened(true);
      float f = Globals.mc.getWindow().getHeight() / 1080.0F;
      double d = Globals.mc.getWindow().getWidth() / (2.0F * f);
      this.classicPanel.setX(d / 2.0);
      this.classicPanel.setY(20.0);
   }

   @Override
   public String getText() {
      return this.classicPanel.getDisplayName();
   }

   public ClickGuiCategoryDockItem(ClickGuiDock clickGuiDock, ClassicPanel classicPanel2) {
      super(clickGuiDock);
      this.classicPanel = classicPanel2;
   }

   @Override
   public boolean isActive() {
      if (!this.classicPanel.isHidden()) {
         return true;
      } else {
         return false;
      }
   }
}
