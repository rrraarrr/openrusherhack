package org.rusherhack.client.impl.gui.panel;

import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.render.RenderContext;

public final class ExternalModulesPanel extends ClassicPanel {
   public final ClickGuiPanelHandler clickGuiPanelHandler;

   @Override
   public void render(RenderContext context, double d, double d2) {
      ClassicPanel classicPanel = this.clickGuiPanelHandler.moduleCategoryMap.get(ModuleCategory.CLIENT);
      if ((Boolean)ClassicTheme.booleanSetting.getValue() && !classicPanel.isHidden()) {
         this.setX(classicPanel.getX());
         this.setY(classicPanel.getY() + classicPanel.getHeight() + 3.0);
      }

      super.render(context, d, d2);
   }

   public ExternalModulesPanel(ClickGuiPanelHandler clickGuiPanelHandler2, ClickGuiPanelHandler clickGuiPanelHandler3) {
      super(clickGuiPanelHandler3, "External");
      this.clickGuiPanelHandler = clickGuiPanelHandler2;
   }
}
