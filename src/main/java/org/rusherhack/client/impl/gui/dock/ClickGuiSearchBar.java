package org.rusherhack.client.impl.gui.dock;
import org.rusherhack.client.impl.gui.panel.ClickGuiPanelHandler;
import org.rusherhack.client.impl.manager.ISearchProvider;
import org.rusherhack.client.impl.manager.ModuleSearchProvider;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.module.IModule;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.render.graphic.IGraphic;
import org.rusherhack.client.api.render.graphic.VectorGraphic;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;
import org.rusherhack.client.api.utils.objects.TextField;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class ClickGuiSearchBar extends DockBarBase {
   private final DockBarBase dockBarBase;
   public static ClickGuiSearchBar INSTANCE;
   private final List<ISearchProvider> iSearchProviderList;
   private final TextField textField = new TextField(this::updateResults);
   private final IGraphic graphic;
   private ISearchProvider hoveredResult;
   private boolean closeHovered;
   public static final Color color = new Color(0.0F, 0.0F, 0.0F, 0.65F);
   private int cursorTicks;

   private void updateResults(String str) {
      Setting setting = null;
      Setting setting2 = null;
      this.iSearchProviderList.clear();
      Iterator it = RusherHackClient.rusherHackClient.getModuleManager().getIModuleList().iterator();

      label120:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            IModule module;
            if (!(module = (IModule)it.next()).isHidden()) {
               String[] strings;
               int n = (strings = module.getAliases()).length;
               int n2;
               int n3 = n2 = 0;

               while (true) {
                  if (n3 >= n) {
                     continue label120;
                  }

                  String str2;
                  if ((str2 = strings[n2]).toLowerCase().contains(str.toLowerCase())) {
                     this.iSearchProviderList.add(new ModuleSearchProvider(module));
                     continue label120;
                  }

                  n3 = ++n2;
               }
            }
         }

         Iterator it3 = RusherHackClient.rusherHackClient.getModuleManager().getIModuleList().iterator();

         label101:
         while (true) {
            for (Iterator it4 = it3; it4.hasNext(); it4 = it3) {
               IModule module2;
               if (!(module2 = (IModule)it3.next()).isHidden()) {
                  Iterator it5 = module2.getSettings().iterator();

                  while (true) {
                     it4 = it5;

                     while (true) {
                        if (!it4.hasNext()) {
                           continue label101;
                        }

                        Setting setting3;
                        if (!(setting3 = (Setting)it5.next()).isHidden()) {
                           String[] strings2;
                           int n4 = (strings2 = setting3.getAliases()).length;
                           int n5;
                           int n6 = n5 = 0;

                           while (true) {
                              if (n6 >= n4) {
                                 setting = setting3;
                                 break;
                              }

                              String str3;
                              if ((str3 = strings2[n5]).toLowerCase().contains(str.toLowerCase())) {
                                 setting = setting3;
                                 this.iSearchProviderList.add(new SearchResultEntry(module2, setting3));
                                 break;
                              }

                              n6 = ++n5;
                           }

                           label82: {
                              if (setting instanceof EnumSetting) {
                                 EnumSetting setting4;
                                 EnumSetting setting5 = setting4 = (EnumSetting)setting3;
                                 String[] strings3;
                                 int n7 = (strings3 = setting5.getOptions(true)).length;

                                 for (int i = 0; i < n7; i++) {
                                    String str4;
                                    if ((str4 = strings3[i]).toLowerCase().contains(str.toLowerCase())) {
                                       setting2 = setting3;
                                       this.iSearchProviderList.add(new SearchResultEntry(module2, setting3, str4));
                                       break label82;
                                    }
                                 }
                              }

                              setting2 = setting3;
                           }

                           Iterator it6 = setting2.getAllSubSettings().iterator();

                           while (it6.hasNext()) {
                              Setting setting6;
                              String[] strings4;
                              int n8 = (strings4 = (setting6 = (Setting)it6.next()).getAliases()).length;

                              for (int j = 0; j < n8; j++) {
                                 if (strings4[j].toLowerCase().contains(str.toLowerCase())) {
                                    this.iSearchProviderList.add(new SearchResultEntry(module2, setting6));
                                    break;
                                 }
                              }
                           }
                           break;
                        }

                        it4 = it5;
                     }
                  }
               }
            }

            if (this.iSearchProviderList.size() > 9) {
               this.iSearchProviderList.removeAll(this.iSearchProviderList.subList(9, this.iSearchProviderList.size()));
            }

            return;
         }
      }
   }

   public ClickGuiSearchBar(DockBarBase dockBarBase2) {
      this.iSearchProviderList = new ArrayList<>();
      this.cursorTicks = 0;
      this.hoveredResult = null;
      this.closeHovered = false;
      INSTANCE = this;
      this.dockBarBase = dockBarBase2;

      VectorGraphic vectorGraphic;
      ClickGuiSearchBar clickGuiSearchBar;
      label13: {
         try {
            vectorGraphic = new VectorGraphic("rusherhack/graphics/cross.svg", 52, 52);
         } catch (Exception e) {
            vectorGraphic = null;
            clickGuiSearchBar = this;
            break label13;
         }

         clickGuiSearchBar = this;
      }

      this.graphic = vectorGraphic;
   }

   private void closeSearch() {
      this.textField.reset();
      this.setFocused(false);
      PanelHandlerBase panelHandlerBase;
      if ((panelHandlerBase = RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler()) instanceof ClickGuiPanelHandler) {
         ((ClickGuiPanelHandler)panelHandlerBase).setDockBarBase(this.dockBarBase);
      }
   }

   @Override
   public boolean hasOutline() {
      return this.isFocused();
   }

   private void renderPart(RenderContext context, double d, double d2, double d3, double d4) {
      context.pose();
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      double d5 = d2 + (this.dockBarBase.getHeight() + 4.0);
      double width = this.getWidth();
      this.getHeight();
      double d6 = d5;

      for (Iterator it = this.iSearchProviderList.iterator(); it.hasNext(); ) {
         ISearchProvider searchProvider = (ISearchProvider)it.next();
         boolean flag = d3 >= this.getX()
            && d3 <= this.getX() + this.getScaledWidth()
            && d4 >= this.getY() + d6 * this.getScale()
            && d4 < (d6 + font.getFontHeight() + 2.0) * this.getScale();

         label25: {
            if (flag) {
               this.hoveredResult = searchProvider;
               Color color2 = this.getAccentColor();
               if (this.isRounded()) {
                  renderer.drawRoundedRectangle(d + 1.0, d6, width - 2.0, font.getFontHeight() + 2.0, this.getCornerRadius() / 2.0, color2.darker().getRGB());
                  break label25;
               }

               renderer.drawRectangle(d + 1.0, d6, width - 2.0, font.getFontHeight() + 2.0, 1.0F, color2.darker().getRGB(), 0);
            }
         }

         font.drawString(searchProvider.getDisplayText(), d + 3.0, d6 + 1.0, -1);
         d6 += font.getFontHeight() + 2.0;
      }
   }

   @Override
   public boolean isExpanded() {
      return true;
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      super.render(context, d, d2);
   }

   @Override
   public boolean charTyped(char ch) {
      if (this.isFocused()) {
         this.textField.charTyped(ch);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void renderContent(RenderContext context, double d, double d2, double d3, double d4) {
      context.pose();
      Globals.mc.getWindow();
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      Color color2 = this.getAccentColor();
      this.hoveredResult = null;
      this.closeHovered = false;
      double d5 = d + 4.0;
      double d6 = d2 + 3.0;
      double d7 = d5 - 1.0;
      ClickGuiSearchBar clickGuiSearchBar;
      if (this.isFocused() && !this.textField.getHighlighted().isEmpty()) {
         clickGuiSearchBar = this;
         String str = this.textField.getDisplayText().substring(0, this.textField.getHighlightStartPos());
         String str2 = this.textField.getDisplayText().substring(this.textField.getHighlightStartPos(), this.textField.getHighlightEndPos());
         String str3 = this.textField.getDisplayText().substring(this.textField.getHighlightEndPos());
         double d8 = d5 + font.getStringWidth(str);
         double d9 = font.getStringWidth(str2);
         double d10 = font.getFontHeight();
         renderer.drawRectangle(d8, d6, d9, d10, -1);
         font.drawString(str3, font.drawString(str2, font.drawString(str, d5, d6, -1, false), d6, 0, false), d6, -1, false);
      } else {
         font.drawString(this.textField.getDisplayText(), d5, d6, -1);
         clickGuiSearchBar = this;
      }

      if (clickGuiSearchBar.isFocused() && this.cursorTicks / 6 % 2 == 0) {
         double d11 = d7 + font.getStringWidth(this.textField.getDisplayText().substring(0, this.textField.getCursorPosition()));
         double d12 = font.getFontHeight();
         renderer.drawRectangle(d11, d6, 1.0, d12, -1);
      }

      if (this.isFocused() && !this.textField.getDisplayText().isBlank() && !this.iSearchProviderList.isEmpty()) {
         renderer.drawRectangle(d, d2 + font.getFontHeight() + 5.0, this.getWidth(), 1.0, color2.darker().getRGB());
         this.renderPart(context, d, d2, d3, d4);
      }

      if (this.graphic != null) {
         double d13 = d + this.getWidth() - 11.0;
         double d14 = d2 + 4.0;
         if (d3 >= this.getX() + this.getScaledWidth() - 12.0 * this.getScale()
            && d3 <= this.getX() + this.getScaledWidth() - 3.0 * this.getScale()
            && d4 >= this.getY() + 3.0 * this.getScale()
            && d4 <= this.getY() + 12.0 * this.getScale()) {
            this.closeHovered = true;
            renderer.drawRoundedRectangle(d13 - 2.0, d14 - 2.0, 11.0, 11.0, 2.0, color2.darker().getRGB());
         }

         renderer.drawGraphicRectangle(this.graphic, d13, d14, 7.0, 7.0);
      }
   }

   @Override
   public double getScale() {
      return RusherHackAPI.getThemeManager().getClickGuiHandler().getScale();
   }

   @Override
   public double getHeight() {
      double height = this.dockBarBase.getHeight();
      if (this.isFocused() && !this.textField.getDisplayText().isBlank() && !this.iSearchProviderList.isEmpty()) {
         height += 6.0;

         for (Iterator it = this.iSearchProviderList.iterator(); it.hasNext(); ) {
            ISearchProvider searchProvider = (ISearchProvider)it.next();
            height += this.getFontRenderer().getFontHeight() + 2.0;
         }
      }

      return height;
   }

   @Override
   public int getBackgroundColor() {
      return color.getRGB();
   }

   @Override
   public Color getAccentColor() {
      return RusherHackClient.rusherHackClient.getThemeManager().getClickGuiTheme().getPrimaryColor();
   }

   @Override
   public double getExpandProgress() {
      return 1.0;
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      if (n == 256) {
         this.closeSearch();
         return true;
      } else if (!this.isFocused()) {
         return false;
      } else if ((n == 257 || n == 335) && !this.iSearchProviderList.isEmpty()) {
         this.iSearchProviderList.get(0).getAction().run();
         return true;
      } else {
         this.textField.keyTyped(n, n2, n3);
         return true;
      }
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.hoveredResult != null) {
         this.hoveredResult.getAction().run();
         return true;
      } else if (this.closeHovered) {
         this.closeSearch();
         return true;
      } else {
         return super.mouseClicked(d, d2, n);
      }
   }

   @Override
   public void tick() {
      this.cursorTicks++;
   }

   @Override
   public double getWidth() {
      return this.dockBarBase.getWidth();
   }
}
