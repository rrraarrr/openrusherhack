package org.rusherhack.client.impl.gui.panel;
import org.rusherhack.client.impl.gui.dock.ClickGuiDock;
import org.rusherhack.client.impl.gui.dock.DockBarBase;
import org.rusherhack.client.impl.module.client.ClickGUI;
import org.rusherhack.client.impl.module.client.CustomFont;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;
import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.impl.render.BlurRenderer;

public final class ClickGuiPanelHandler extends ClassicPanelHandler {
   final HashMap<ModuleCategory, ClassicPanel> moduleCategoryMap = new HashMap<>();
   private DockBarBase dockBarBase;
   private ClassicPanel externalModulesPanel = null;

   public void renderPanelElement(ClassicPanel classicPanel, RenderContext context, double d, double d2) {
      super.renderElement(classicPanel, context, d, d2);
   }

   public boolean isPanelHovered(ClassicPanel classicPanel, double d, double d2) {
      if (classicPanel == super.classicPanel) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      boolean flag;
      if (!(flag = super.keyTyped(n, n2, n3))) {
         flag = this.dockBarBase.keyTyped(n, n2, n3);
      }

      return flag;
   }

   @Override
   public void initialize() {
      this.moduleCategoryMap.clear();
      this.createPanels();
      Iterator it = RusherHackClient.rusherHackClient.getModuleManager().getIModuleList().iterator();

      label35:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            IModule module = (IModule)it.next();
            if (!(Boolean)ClickGUI.booleanSetting.getValue() && RusherHackClient.rusherHackClient.getModuleManager().isExternalModule(module) && module.getCategory().isDefaultCategory()) {
               if (this.externalModulesPanel == null) {
                  continue label35;
               }

               it2 = it;
               this.externalModulesPanel.addItem(module);
            } else {
               this.moduleCategoryMap.get(module.getCategory()).addItem(module);
               it2 = it;
            }
         }

         Iterator it3;
         it2 = it3 = this.moduleCategoryMap.values().iterator();

         while (it2.hasNext()) {
            ClassicPanel classicPanel = (ClassicPanel)it3.next();
            it2 = it3;
            classicPanel.sort();
         }

         this.dockBarBase = new ClickGuiDock(2);
         return;
      }
   }

   public ClickGuiPanelHandler(ClassicTheme classicTheme) {
      super(classicTheme);
      this.dockBarBase = null;
   }

   @Override
   public void tick() {
      super.tick();
      this.dockBarBase.tick();
   }

   @Override
   public void renderElements(RenderContext context, double d, double d2) {
      if ((Boolean)ClassicTheme.blur.getValue() && !(Boolean)ClassicTheme.screen.getValue()) {
         float f = this.getScale();
         BlurRenderer.INSTANCE.begin();
         Iterator it = this.panels.iterator();

         while (it.hasNext()) {
            ClassicPanel classicPanel = (ClassicPanel)it.next();
            if (!this.isEnabled(classicPanel)) {
            } else {
               float f2 = (float)classicPanel.getX() * f;
               float f3 = (float)classicPanel.getY() * f;
               float f4 = (float)classicPanel.getWidth() * f;
               float f5 = (float)classicPanel.getHeight() * f;
               BlurRenderer.INSTANCE.addRect(f2, f3, f2 + f4, f3 + f5);
            }
         }

         BlurRenderer.INSTANCE.end();
         BlurRenderer.INSTANCE.applyBlur(ClassicTheme.strength.getValue());
      }

      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      GuiGraphics graphics = context.graphics();
      Matrix3x2fStack pose = context.pose();
      this.classicPanel = this.findHoveredPanel(d, d2);
      renderer.begin(graphics, font);
      font.setDefaultShadowState((Boolean)CustomFont.INSTANCE.shadowSetting.getValue());
      Iterator it2 = this.getElements().iterator();

      label32:
      while (true) {
         for (Iterator it3 = it2; it3.hasNext(); it3 = it2) {
            ClassicPanel classicPanel2 = (ClassicPanel)it2.next();
            if (this.isEnabled(classicPanel2)) {
               this.renderPanelElement(classicPanel2, context, d, d2);
               if ((Boolean)ClassicTheme.dim.getValue() && classicPanel2.shouldShowTooltip()) {
                  pose.pushMatrix();
                  pose.translate((float)classicPanel2.getX(), (float)classicPanel2.getY());
                  renderer.scissorBox(0.0, 13.0, classicPanel2.getWidth(), classicPanel2.getHeight() - 12.0 - 1.0);
                  int n = classicPanel2.getTooltipAlphaColor();
                  ClassicPanelItem classicPanelItem = classicPanel2.getLastHoveredItem();
                  renderer.drawRectangle(0.0, 0.0, classicPanel2.getWidth(), classicPanelItem.getY() - classicPanel2.getY(), n);
                  double y = classicPanelItem.getY();
                  renderer.drawRectangle(0.0, y + classicPanelItem.getHeight(true) - classicPanel2.getY(), classicPanel2.getWidth(), classicPanel2.getHeight(), n);
                  renderer.popScissorBox();
                  pose.popMatrix();
               }
               continue label32;
            }
         }

         renderer.end();
         return;
      }
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      super.render(context, d, d2);
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      Matrix3x2fStack pose = context.pose();
      pose.pushMatrix();
      pose.translate(0.0F, 0.0F);
      renderer.begin(context.graphics(), font);
      font.setDefaultShadowState((Boolean)CustomFont.INSTANCE.shadowSetting.getValue());
      this.dockBarBase.render(context, d, d2);
      if (!this.dockBarBase.isExpanded()) {
         this.dockBarBase.setExpanded(true);
      }

      renderer.end();
      pose.popMatrix();
   }

   private void createPanels() {

      for (Iterator it = ModuleCategory.getCategories().iterator(); it.hasNext(); ) {
         ModuleCategory moduleCategory;
         ClassicPanel classicPanel;
         ModuleCategory moduleCategory2;
         if ((moduleCategory = (ModuleCategory)it.next()).equals(ModuleCategory.EXTERNAL)) {
            this.externalModulesPanel = classicPanel = new ExternalModulesPanel(this, this);
            moduleCategory2 = moduleCategory;
         } else {
            classicPanel = this.buildPanel(moduleCategory.getName());
            moduleCategory2 = moduleCategory;
         }

         if (!moduleCategory2.isDefaultCategory() && !moduleCategory.equals(ModuleCategory.EXTERNAL)) {
            classicPanel.setVisible(false);
         }

         this.moduleCategoryMap.put(moduleCategory, classicPanel);
         this.addPanel(classicPanel);
         RusherHackAPI.getRegistry().register(classicPanel);
      }
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.dockBarBase.mouseClicked(d, d2, n)) {
         super.mouseClicked(-1.0, -1.0, n);
         return true;
      } else {
         return super.mouseClicked(d, d2, n);
      }
   }

   public void setDockBarBase(DockBarBase dockBarBase2) {
      this.dockBarBase = dockBarBase2;
   }

   @Override
   public boolean charTyped(char ch) {
      boolean flag;
      if (!(flag = super.charTyped(ch))) {
         flag = this.dockBarBase.charTyped(ch);
      }

      return flag;
   }

   @Override
   public void setDefaultPositions() {
      float f = Globals.mc.getWindow().getHeight() / 1080.0F;
      int n = (int)(Globals.mc.getWindow().getWidth() / (2.0F * f));
      ModuleCategory[] moduleCategorys = new ModuleCategory[]{ModuleCategory.CHAT, null, null, null, null, null, null, null};
      moduleCategorys[1] = ModuleCategory.COMBAT;
      moduleCategorys[2] = ModuleCategory.MISC;
      moduleCategorys[3] = ModuleCategory.MOVEMENT;
      moduleCategorys[4] = ModuleCategory.PLAYER;
      moduleCategorys[5] = ModuleCategory.RENDER;
      moduleCategorys[6] = ModuleCategory.WORLD;
      moduleCategorys[7] = ModuleCategory.CLIENT;
      double d = moduleCategorys.length * 95 * ClickGUI.scale.getValue();
      double d2 = Math.max(0.0, (n - d) / 2.0);
      double d3 = 50.0;
      int n2 = moduleCategorys.length;

      for (int i = 0; i < n2; ) {
         ModuleCategory moduleCategory = moduleCategorys[i];
         ClassicPanel classicPanel = this.moduleCategoryMap.get(moduleCategory);
         classicPanel.setX(d2);
         classicPanel.setY(d3);
         classicPanel.setOpened(true);
         classicPanel.setVisible(true);
         i++;
         d2 += 95.0;
      }

      ClassicPanel classicPanel2 = this.moduleCategoryMap.get(ModuleCategory.CLIENT);
      double d4 = d2;
      double d5 = classicPanel2.getY() + classicPanel2.getHeight() + 3.0;
      Iterator it = this.moduleCategoryMap.entrySet().iterator();

      while (it.hasNext()) {
         Entry entry;
         if (((ModuleCategory)(entry = (Entry)it.next()).getKey()).isDefaultCategory()) {
         } else {
            ClassicPanel classicPanel3 = (ClassicPanel)entry.getValue();
            if (((ModuleCategory)entry.getKey()).equals(ModuleCategory.EXTERNAL)) {
               classicPanel3.setOpened(true);
            }

            classicPanel3.setX(d4);
            classicPanel3.setY(d5);
            d5 += classicPanel3.getHeight() + 3.0;
         }
      }

      this.positionsInitialized = true;
   }

   @Override
   public boolean consumeMouseClick(double d, double d2, int n) {
      return super.consumeMouseClick(d, d2, n);
   }
   public boolean isElementHovered(org.rusherhack.client.impl.gui.panel.ClassicPanel _a0, double _a1, double _a2) { return this.isPanelHovered(_a0, _a1, _a2); }
   public void renderElement(org.rusherhack.client.impl.gui.panel.ClassicPanel _a0, org.rusherhack.client.api.render.RenderContext _a1, double _a2, double _a3) { this.renderPanelElement(_a0, _a1, _a2, _a3); }
}
