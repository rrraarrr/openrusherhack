package org.rusherhack.client.impl.gui.panel;
import org.rusherhack.client.impl.gui.setting.SettingRowBase;
import org.rusherhack.client.impl.module.client.ClickGUI;

import com.google.common.collect.Lists;
import java.util.Iterator;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.setting.Setting;

public abstract class ClassicPanelHandler extends PanelHandlerBase<ClassicPanel> {
   public ClassicPanel classicPanel = null;
   public final ClassicTheme classicTheme;

   public void focusItem(IFeature feature, Setting<?> setting) {
      Iterator it = this.panels.iterator();

      label43:
      while (it.hasNext()) {
         ClassicPanel classicPanel2;
         Iterator it2 = (classicPanel2 = (ClassicPanel)it.next()).getItemList().iterator();

         while (true) {
            Iterator it3 = it2;

            while (true) {
               if (!it3.hasNext()) {
                  continue label43;
               }

               ClassicPanelItem classicPanelItem;
               if (!((classicPanelItem = (ClassicPanelItem)it2.next()) instanceof FeaturePanelItemBase)) {
                  break;
               }

               FeaturePanelItemBase featurePanelItemBase;
               if ((featurePanelItemBase = (FeaturePanelItemBase)classicPanelItem).getFeature().equals(feature)) {
                  FeaturePanelItemBase featurePanelItemBase2 = featurePanelItemBase;
                  classicPanel2.setOpened(true);
                  if (setting != null) {
                     featurePanelItemBase.setOpened(true);
                     Iterator it4 = featurePanelItemBase.getSubItemList().iterator();

                     while (it4.hasNext()) {
                        ClassicPanelItem classicPanelItem2;
                        SettingRowBase settingRowBase;
                        if ((classicPanelItem2 = (ClassicPanelItem)it4.next()) instanceof SettingRowBase && (settingRowBase = (SettingRowBase)classicPanelItem2).getSetting().equals(setting)) {
                           featurePanelItemBase2 = settingRowBase;
                        }
                     }
                  }

                  final SettingPanelItemBase settingPanelItemBase = featurePanelItemBase2;
                  RusherHackAPI.schedule(() -> {
                     ClassicPanel classicPanel3 = classicPanel2;
                     boolean flag = settingPanelItemBase.getY() + settingPanelItemBase.getHeight(false) > classicPanel3.getY() + classicPanel3.getHeight();

                     boolean flag2 = flag;
                     if (settingPanelItemBase.getY() < classicPanel3.getY() + 12.0) {
                        flag = true;
                     } else {
                        flag = false;
                     }

                     boolean flag3 = flag;
                     if (!flag2 && !flag3) {
                        flag = false;
                     } else {
                        flag = true;
                     }

                     label27: {
                        boolean flag4 = flag;
                        if (flag4) {
                           if (flag2) {
                              double d = settingPanelItemBase.getY() + settingPanelItemBase.getHeight(false) - (classicPanel3.getY() + classicPanel3.getHeight());
                              classicPanel3.getScrollbar().scroll(classicPanel3.getScrollbar().getScrollOffset() + d + 10.0);
                              break label27;
                           }

                           double d2 = classicPanel3.getY() + 12.0 - settingPanelItemBase.getY();
                           classicPanel3.getScrollbar().scroll(classicPanel3.getScrollbar().getScrollOffset() - d2 - 10.0);
                        }
                     }

                     settingPanelItemBase.flashError();
                  });
                  return;
               }

               it3 = it2;
            }
         }
      }
   }

   public ClassicPanel getClassicPanel() {
      return this.classicPanel;
   }

   public ClassicPanelHandler(ClassicTheme classicTheme2) {
      super(false);
      this.classicTheme = classicTheme2;
   }

   @Override
   public void renderElements(RenderContext context, double d, double d2) {
      this.classicPanel = this.findHoveredPanel(d, d2);
      super.renderElements(context, d, d2);
   }

   public ClassicPanel buildPanel(String str) {
      return new ClassicPanel(this, str);
   }

   public ClassicPanelItem getHoveredItem() {
      return this.classicPanel != null ? this.classicPanel.getHoveredSubItem() : null;
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      super.render(context, d, d2);
      ClassicPanelItem classicPanelItem;
      if (this.classicPanel != null && (classicPanelItem = this.classicPanel.getHoveredSubItem()) instanceof FeaturePanelItemBase) {
         FeaturePanelItemBase featurePanelItemBase = (FeaturePanelItemBase)classicPanelItem;
         ClassicTheme.INSTANCE.requestTooltip(featurePanelItemBase.getFeature());
      }
   }

   @Override
   public float getScale() {
      float f = super.getScale() * ClickGUI.scale.getValue();
      if ((Boolean)ClassicTheme.displayScaling.getValue()) {
         float f2 = Globals.mc.getWindow().getHeight() / 1080.0F;
         f *= f2;
      }

      return f;
   }

   public ClassicPanel findHoveredPanel(double d, double d2) {
      Iterator it = Lists.reverse(this.getElements()).iterator();

      ClassicPanel classicPanel2;
      label21:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            classicPanel2 = (ClassicPanel)it.next();
            if (this.isEnabled(classicPanel2)) {
               if (super.isElementHovered(classicPanel2, d, d2)) {
                  break label21;
               }
               continue label21;
            }
         }

         return null;
      }

      return classicPanel2;
   }
   public org.rusherhack.client.impl.gui.panel.ClassicPanel createPanel(java.lang.String _a0) { return this.buildPanel(_a0); }
}
