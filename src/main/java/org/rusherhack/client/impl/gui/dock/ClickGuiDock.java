package org.rusherhack.client.impl.gui.dock;
import org.rusherhack.client.impl.gui.panel.ClassicPanel;
import org.rusherhack.client.impl.gui.panel.ClickGuiPanelHandler;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.ElementBase;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;

public final class ClickGuiDock extends DockItemBar<DockItemBase> {
   private final List<DockItemBase> dockItemBaseList = new ArrayList<>();
   private final ClickGuiSearchBar clickGuiSearchBar = new ClickGuiSearchBar(this);

   @Override
   public IFontRenderer getFontRenderer() {
      return RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().getFontRenderer();
   }

   @Override
   public void setExpanded(boolean flag) {
      super.setExpanded(true);
   }

   @Override
   public List<DockItemBase> getItems() {
      return this.dockItemBaseList;
   }

   @Override
   public boolean charTyped(char ch) {
      return super.charTyped(ch);
   }

   @Override
   public IRenderer2D getRenderer() {
      return RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().getRenderer();
   }

   @Override
   public Color getAccentColor() {
      return RusherHackClient.rusherHackClient.getThemeManager().getClickGuiTheme().getPrimaryColor();
   }

   @Override
   public double getScale() {
      return RusherHackAPI.getThemeManager().getClickGuiHandler().getScale();
   }

   public ClickGuiDock(int n) {
      super(n);
      Iterator it = RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().getElements().iterator();

      while (it.hasNext()) {
         ElementBase elementBase;
         if ((elementBase = (ElementBase)it.next()) instanceof ClassicPanel) {
            ClassicPanel classicPanel = (ClassicPanel)elementBase;
            this.dockItemBaseList.add(new ClickGuiCategoryDockItem(this, classicPanel));
         }
      }

      this.dockItemBaseList.add(new ClickGuiSearchDockItem(this, this));
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      if (n == 70 && (n3 & 2) != 0) {
         this.focusSearch();
         return true;
      } else {
         return false;
      }
   }

   void focusSearch() {
      PanelHandlerBase panelHandlerBase;
      if ((panelHandlerBase = RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler()) instanceof ClickGuiPanelHandler) {
         ((ClickGuiPanelHandler)panelHandlerBase).setDockBarBase(this.clickGuiSearchBar);
         this.clickGuiSearchBar.setFocused(true);
      }
   }
}
