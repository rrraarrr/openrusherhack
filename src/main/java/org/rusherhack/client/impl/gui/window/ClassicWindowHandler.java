package org.rusherhack.client.impl.gui.window;
import org.rusherhack.client.impl.gui.dock.WindowTaskbarDock;
import org.rusherhack.client.impl.gui.panel.ClassicTheme;
import org.rusherhack.client.impl.util.enums.DockSide;
import org.rusherhack.client.impl.module.client.CustomFont;

import com.google.common.collect.Lists;
import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.window.ResizeableWindow;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.render.graphic.IGraphic;
import org.rusherhack.client.api.render.graphic.VectorGraphic;
import org.rusherhack.client.api.ui.window.WindowContentHandlerBase;
import org.rusherhack.client.api.ui.window.WindowHandlerBase;
import org.rusherhack.client.api.ui.window.WindowHandlerBase$WindowSide;
import org.rusherhack.client.api.ui.window.WindowViewHandlerBase;
import org.rusherhack.client.api.ui.window.content.component.ComboBoxComponent;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.ui.window.view.ListView$Column;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.client.impl.render.BlurRenderer;
import org.rusherhack.core.interfaces.IPinnable;
import org.rusherhack.core.utils.ColorUtils;

public final class ClassicWindowHandler extends WindowHandlerBase {
   private IGraphic crossIcon = null;
   private ContextAction contextAction;
   private static final int ICON_SIZE = 8;
   private static final int PADDING = 10;
   private final WindowContentHandler windowContentHandler;
   ComboBoxComponent openComboBox;
   private int contextMenuX;
   private static final int TITLE_BAR_HEIGHT = 12;
   private final WindowTaskbarDock windowTaskbarDock;
   ListView$Column hoveredColumn;
   private Window window;
   WindowView windowView;
   private int contextMenuY;
   ComboBoxComponent hoveredComboBox;
   private IGraphic pinIcon = null;
   List<ContextAction> contextActionList;
   private IGraphic pinAltIcon = null;
   private static final int RESIZE_HANDLE_SIZE = 7;
   private static final int CLOSE_ICON_SIZE = 8;
   private final WindowViewHandler windowViewHandler;

   public WindowTaskbarDock getWindowTaskbarDock() {
      return this.windowTaskbarDock;
   }

   @Override
   public WindowViewHandlerBase getViewHandler() {
      return this.windowViewHandler;
   }

   private Window getTopHoveredWindow(double d, double d2) {
      Iterator it = Lists.reverse(RusherHackAPI.getWindowManager().getVisibleWindows()).iterator();

      while (it.hasNext()) {
         Window window2 = (Window)it.next();
         if (super.isElementHovered(window2, d, d2)) {
            return window2;
         }
      }

      return null;
   }

   @Override
   public void renderElement(Window window2, RenderContext context, double d, double d2) {
      List list = RusherHackAPI.getWindowManager().getVisibleWindows();
      int size = list.size();
      Window window3 = (Window)list.get(size - 1);
      if (window2.equals(window3)) {
         float f = this.getScale();
         if ((Boolean)ClassicTheme.blur.getValue()) {
            BlurRenderer.INSTANCE.begin();
            float f2 = (float)window2.getX() * f;
            float f3 = (float)window2.getY() * f;
            float f4 = (float)window2.getWidth() * f;
            float f5 = (float)window2.getHeight() * f;
            BlurRenderer.INSTANCE.addRect(f2, f3, f2 + f4, f3 + f5);
            BlurRenderer.INSTANCE.end();
            BlurRenderer.INSTANCE.applyBlur(ClassicTheme.strength.getValue());
         }
      }

      super.renderElement(window2, context, d, d2);
   }

   public ClassicWindowHandler(ClassicTheme classicTheme) {
      this.contextActionList = null;
      this.contextMenuX = 0;
      this.contextMenuY = 0;
      this.contextAction = null;
      this.window = null;
      this.windowView = null;
      this.hoveredColumn = null;
      this.hoveredComboBox = null;
      this.openComboBox = null;
      this.windowViewHandler = new WindowViewHandler(this, this);
      this.windowContentHandler = new WindowContentHandler(this, this);
      this.windowTaskbarDock = new WindowTaskbarDock(2);
      this.windowTaskbarDock.setDockSide(DockSide.BOTTOM);

      try {
         this.crossIcon = new VectorGraphic("rusherhack/graphics/cross.svg", 52, 52);
         this.pinIcon = new VectorGraphic("rusherhack/graphics/pin.svg", 64, 64);
         this.pinAltIcon = new VectorGraphic("rusherhack/graphics/pin_alt.svg", 64, 64);
      } catch (Exception e) {
         RusherHackClient.logger.error("Failed to load window icons", new Object[]{e});
      }
   }

   private void renderContextMenu(double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      double d3 = 0.0;
      double d4 = 1.0;

      for (Iterator it = this.contextActionList.iterator(); it.hasNext(); d4 += font.getFontHeight() + 1.0) {
         ContextAction contextAction2 = (ContextAction)it.next();
         double d5 = font.getStringWidth(contextAction2.name()) + 10.0;
         d3 = Math.max(d3, d5);
      }

      ClassicWindowHandler classicWindowHandler;
      if ((this.contextMenuX + d3) * this.getScale() > Globals.mc.getWindow().getGuiScaledWidth()) {
         float f = Globals.mc.getWindow().getGuiScaledWidth();
         classicWindowHandler = this;
         this.contextMenuX = (int)(f / this.getScale() - d3);
      } else {
         if ((this.contextMenuY + d4) * this.getScale() > Globals.mc.getWindow().getGuiScaledHeight()) {
            this.contextMenuY = (int)(Globals.mc.getWindow().getGuiScaledHeight() / this.getScale() - d4);
         }

         classicWindowHandler = this;
      }

      double d6 = classicWindowHandler.contextMenuX;
      double d7 = this.contextMenuY;
      renderer.drawRectangle(d6, d7, d3, d4, ColorUtils.transparency(0, 0.8F));

      for (int i = 0; i < this.contextActionList.size(); ) {
         ContextAction contextAction3 = this.contextActionList.get(i);
         double d8 = d7 + 1.0 + i * (font.getFontHeight() + 1.0);
         if (d >= d6 && d <= d6 + d3 && d2 >= d8 && d2 <= d8 + font.getFontHeight()) {
            renderer.drawRectangle(d6, d8 - 1.0, d3, font.getFontHeight() + 2.0, RusherHackAPI.colors().primaryColor().getValueRGB());
            this.contextAction = contextAction3;
         }

         String str = contextAction3.name();
         double d9 = d6 + 2.0;
         double d10 = d8 + 1.0;
         i++;
         font.drawString(str, d9, d10, -1);
      }
   }

   @Override
   public void renderElements(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      context.pose();
      renderer.isBuilding();
      this.contextAction = null;
      this.window = this.getTopHoveredWindow(d, d2);
      this.windowView = null;
      this.hoveredColumn = null;
      this.hoveredComboBox = null;
      List list = RusherHackAPI.getWindowManager().getVisibleWindows();
      if ((Boolean)ClassicTheme.blur.getValue() && !(Boolean)ClassicTheme.screen.getValue()) {
         BlurRenderer.INSTANCE.begin();
         float f = this.getScale();
         Iterator it = list.iterator();

         while (it.hasNext()) {
            Window window2 = (Window)it.next();
            float f2 = (float)window2.getX() * f;
            float f3 = (float)window2.getY() * f;
            float f4 = (float)window2.getWidth() * f;
            float f5 = (float)window2.getHeight() * f;
            BlurRenderer.INSTANCE.addRect(f2, f3, f2 + f4, f3 + f5);
         }

         BlurRenderer.INSTANCE.end();
         BlurRenderer.INSTANCE.applyBlur(ClassicTheme.strength.getValue());
      }

      super.renderElements(context, d, d2);
      if (Globals.mc.screen == null) {
         this.contextActionList = null;
      } else {
         renderer.begin(context.graphics(), font);
         if (this.openComboBox != null) {
            ComboBoxComponent comboBoxComponent = this.openComboBox;
            if (this.openComboBox.isOpen()) {
               double x = comboBoxComponent.getX();
               double y = comboBoxComponent.getY();
               double d3 = comboBoxComponent.getWidth() + 12.0 + 2.0;
               double height = comboBoxComponent.getHeight();
               double d4 = comboBoxComponent.getOptions().size() * height;
               renderer.drawRectangle(x, y + height, d3, d4, Color.BLACK.getRGB());

               for (int i = 0; i < comboBoxComponent.getOptions().size(); i++) {
                  String str = comboBoxComponent.getOptions().get(i);
                  double d5 = y + height * (i + 1);
                  boolean flag = d >= x && d <= x + d3 && d2 >= d5 && d2 <= d5 + height;

                  if (flag) {
                     renderer.drawRectangle(x, d5, d3, height, this.getWindowColor(comboBoxComponent.getWindow()).getRGB());
                  }

                  font.drawString(str, x + 2.0, d5 + 1.0, flag ? -1 : -5592406);
               }
            }
         }

         if (Globals.mc.screen == RusherHackAPI.getThemeManager().getWindowsScreen()) {
            int n = Globals.mc.getWindow().getGuiScale();
            Globals.mc.getWindow().setGuiScale(2);
            this.windowTaskbarDock.render(context, d, d2);
            Globals.mc.getWindow().setGuiScale(n);
         }

         if (this.contextActionList != null) {
            this.renderContextMenu(d, d2);
         }

         renderer.end();
      }
   }

   @Override
   public IFontRenderer getFontRenderer() {
      return CustomFont.INSTANCE.isToggled() && CustomFont.INSTANCE.windows.getValue() ? CustomFont.INSTANCE.getFontRenderer() : CustomFont.INSTANCE.getVanillaFontRenderer();
   }

   @Override
   public WindowContentHandlerBase getContentHandler() {
      return this.windowContentHandler;
   }

   @Override
   public int getFramePadding(WindowHandlerBase$WindowSide windowSide) {
      byte b = 1;
      if (windowSide == WindowHandlerBase$WindowSide.TOP) {
         b += 12;
      }

      return b;
   }

   @Override
   public void renderWindowFrame(Window window2, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      Color color = this.getWindowColor(window2);
      renderer.drawRectangle(window2.getX(), window2.getY(), window2.getWidth(), window2.getHeight(), ColorUtils.transparency(0, 0.5F));
      boolean flag = window2.isHovered(d, d2) && d >= window2.getX() && d <= window2.getX() + window2.getWidth() && d2 >= window2.getY() && d2 <= window2.getY() + 12.0;

      boolean flag2 = flag;
      renderer.drawRectangle(window2.getX(), window2.getY(), window2.getWidth(), 12.0, !window2.isFocused() && flag2 ? color.brighter().getRGB() : color.getRGB());
      font.drawString(window2.getDisplayName(), window2.getX() + 2.0, window2.getY() + 2.0, -1);
      if (window2 instanceof ResizeableWindow) {
         renderer.drawLine(
            window2.getX() + window2.getWidth() - 7.0,
            window2.getY() + window2.getHeight(),
            window2.getX() + window2.getWidth(),
            window2.getY() + window2.getHeight() - 7.0,
            1.0F,
            color.getRGB()
         );
         renderer.drawLine(
            window2.getX() + window2.getWidth() - 2.3333333333333335,
            window2.getY() + window2.getHeight(),
            window2.getX() + window2.getWidth(),
            window2.getY() + window2.getHeight() - 2.3333333333333335,
            1.0F,
            color.getRGB()
         );
         renderer.drawLine(
            window2.getX() + window2.getWidth() - 4.666666666666667,
            window2.getY() + window2.getHeight(),
            window2.getX() + window2.getWidth(),
            window2.getY() + window2.getHeight() - 4.666666666666667,
            1.0F,
            color.getRGB()
         );
      }

      renderer.drawRectangleOutline(window2.getX(), window2.getY(), window2.getWidth(), window2.getHeight(), 1.0F, color.getRGB());
      if (flag2
         && d >= window2.getX() + window2.getWidth() - 4.0 - 8.0
         && d <= window2.getX() + window2.getWidth()
         && d2 >= window2.getY() + 1.0
         && d2 <= window2.getY() + 12.0) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag3 = flag;
      if (flag3) {
         renderer.drawRectangle(window2.getX() + window2.getWidth() - 4.0 - 8.0, window2.getY(), 12.0, 12.0, ColorUtils.transparency(0, 0.35F));
      }

      if (this.crossIcon != null) {
         renderer.drawGraphicRectangle(this.crossIcon, window2.getX() + window2.getWidth() - 2.0 - 8.0, window2.getY() + 2.0, 8.0, 8.0);
      }

      if (window2 instanceof IPinnable pinnable) {
         if (flag2
            && d >= window2.getX() + window2.getWidth() - 4.0 - 8.0 - 4.0 - 8.0
            && d <= window2.getX() + window2.getWidth() - 8.0 - 4.0
            && d2 >= window2.getY() + 1.0
            && d2 <= window2.getY() + 12.0) {
            flag = true;
         } else {
            flag = false;
         }

         boolean flag4 = flag;
         if (flag4) {
            renderer.drawRectangle(window2.getX() + window2.getWidth() - 4.0 - 8.0 - 4.0 - 8.0, window2.getY(), 12.0, 12.0, ColorUtils.transparency(0, 0.35F));
         }

         IGraphic graphic = pinnable.isPinned() ? this.pinAltIcon : this.pinIcon;
         if (graphic != null) {
            renderer.drawGraphicRectangle(graphic, window2.getX() + window2.getWidth() - 2.0 - 8.0 - 4.0 - 8.0, window2.getY() + 2.0, 8.0, 8.0);
         }
      }
   }

   @Override
   public boolean consumeMouseClick(double d, double d2, int n) {
      byte b;
      ClassicWindowHandler classicWindowHandler;
      b = 95;
      classicWindowHandler = this;
      label87:
      if (classicWindowHandler.contextActionList != null && n == 0 && classicWindowHandler.contextAction != null) {
         boolean flag;
         try {
            classicWindowHandler.contextAction.action().run();
            classicWindowHandler.contextActionList = null;
            flag = true;
         } catch (Exception e) {
            RusherHackClient.logger.error("Error while executing context action", new Object[]{e});
            break label87;
         }

         return flag;
      }

      ClassicWindowHandler classicWindowHandler2 = classicWindowHandler;
      if (b != 0) {
         if (classicWindowHandler.openComboBox != null) {
            ComboBoxComponent comboBoxComponent;
            ComboBoxComponent comboBoxComponent2 = comboBoxComponent = classicWindowHandler.openComboBox;
            ComboBoxComponent comboBoxComponent3 = classicWindowHandler.openComboBox;
            ComboBoxComponent comboBoxComponent4 = classicWindowHandler.openComboBox;
            double x = classicWindowHandler.openComboBox.getX();
            double y = comboBoxComponent4.getY();
            double d3 = comboBoxComponent3.getWidth() + 12.0 + 2.0;
            double height = comboBoxComponent2.getHeight();
            int n2;
            int n3 = n2 = 0;

            while (true) {
               label65:
               if (n3 < comboBoxComponent.getOptions().size()) {
                  String str = comboBoxComponent.getOptions().get(n2);
                  double d4 = y + height * (n2 + 1);
                  double d5;
                  n3 = (d5 = d - x) == 0.0 ? 0 : (d5 < 0.0 ? -1 : 1);
                  if (b == 0) {
                     break;
                  }

                  if (b == 0) {
                     continue;
                  }

                  if (n3 >= 0) {
                     double d6;
                     n3 = (d6 = d - (x + d3)) == 0.0 ? 0 : (d6 < 0.0 ? -1 : 1);
                     if (b == 0) {
                        continue;
                     }

                     if (n3 <= 0) {
                        double d7;
                        n3 = (d7 = d2 - d4) == 0.0 ? 0 : (d7 < 0.0 ? -1 : 1);
                        if (b == 0) {
                           continue;
                        }

                        if (n3 >= 0) {
                           double d8;
                           n3 = (d8 = d2 - (d4 + height)) == 0.0 ? 0 : (d8 < 0.0 ? -1 : 1);
                           if (b == 0) {
                              continue;
                           }

                           if (n3 <= 0) {
                              comboBoxComponent.setSelected(str);
                              break label65;
                           }
                        }
                     }
                  }

                  n3 = ++n2;
                  continue;
               }

               comboBoxComponent.setOpen(false);
               n3 = 1;
               classicWindowHandler.openComboBox = null;
               break;
            }

            return (n3 != 0);
         }

         classicWindowHandler2 = classicWindowHandler;
         classicWindowHandler.contextActionList = new ArrayList<>();
      }

      boolean flag2 = classicWindowHandler2.windowTaskbarDock.isHovered(d, d2);
      label79:
      if (b != 0) {
         if (flag2) {
            flag2 = classicWindowHandler.windowTaskbarDock.mouseClicked(d, d2, n);
            if (b == 0) {
               break label79;
            }

            if (flag2) {
               flag2 = true;
               break label79;
            }
         }

         flag2 = false;
      }

      byte b2 = (byte)(flag2 ? 1 : 0);
      super.consumeMouseClick(d, d2, n);
      int size = classicWindowHandler.contextActionList.size();
      if (b != 0) {
         if (size > 0) {
            classicWindowHandler.contextMenuX = (int)d;
            classicWindowHandler.contextMenuY = (int)d2;
            return true;
         }

         classicWindowHandler.contextActionList = null;
         size = b2;
      }

      return (size != 0);
   }

   @Override
   public boolean consumeElementMouseClick(Window window2, double d, double d2, int n) {
      if (!window2.isHovered(d, d2)) {
         return false;
      }

      boolean flag = d >= window2.getX() + window2.getWidth() - 4.0 - 8.0 && d <= window2.getX() + window2.getWidth() && d2 >= window2.getY() + 1.0 && d2 <= window2.getY() + 12.0;

      boolean flag2 = flag;
      if (flag2) {
         window2.onClose();
         return true;
      }

      if (window2 instanceof IPinnable pinnable) {
         if (d >= window2.getX() + window2.getWidth() - 4.0 - 8.0 - 4.0 - 8.0
            && d <= window2.getX() + window2.getWidth() - 8.0 - 4.0
            && d2 >= window2.getY() + 1.0
            && d2 <= window2.getY() + 12.0) {
            flag = true;
         } else {
            flag = false;
         }

         boolean flag3 = flag;
         if (flag3) {
            boolean flag4 = !pinnable.isPinned();

            pinnable.setPinned(flag4);
            return true;
         }
      }

      this.moveElementToTop(window2);
      window2.setFocused(true);
      if (d2 >= window2.getY() && d2 <= window2.getY() + 12.0) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag5 = flag;
      if (d >= window2.getX() + window2.getWidth() - 7.0
         && d <= window2.getX() + window2.getWidth()
         && d2 >= window2.getY() + window2.getHeight() - 7.0
         && d2 <= window2.getY() + window2.getHeight()) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag6 = flag;
      if (flag5 && n == 0) {
         double d3 = d - window2.getX();
         double d4 = d2 - window2.getY();
         window2.setDragging(true, d3, d4);
      } else if (window2 instanceof ResizeableWindow resizeableWindow && flag6) {
         double d5 = d - window2.getWidth();
         double d6 = d2 - window2.getHeight();
         resizeableWindow.setResizing(true, d5, d6);
      } else {
         window2.mouseClicked(d, d2, n);
      }

      return true;
   }

   @Override
   public boolean isElementHovered(Window window2, double d, double d2) {
      if (this.window == window2) {
         return true;
      } else {
         return false;
      }
   }
}
