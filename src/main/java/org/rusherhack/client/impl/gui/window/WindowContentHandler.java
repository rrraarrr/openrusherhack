package org.rusherhack.client.impl.gui.window;

import java.awt.Color;
import java.util.Iterator;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.window.WindowContentHandlerBase;
import org.rusherhack.client.api.ui.window.content.ListItemContent;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.content.component.CheckBoxComponent;
import org.rusherhack.client.api.ui.window.content.component.ComboBoxComponent;
import org.rusherhack.client.api.ui.window.content.component.TextFieldComponent;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.ListView$Column;
import org.rusherhack.client.api.ui.window.view.ListView$ListItemView;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.core.utils.ColorUtils;

public final class WindowContentHandler extends WindowContentHandlerBase {
   private final ClassicWindowHandler handler;
   public final ClassicWindowHandler parentHandler;

   @Override
   public void renderTextField(TextFieldComponent textFieldComponent, double d, double d2, WindowView windowView) {
      IRenderer2D renderer = windowView.getRenderer();
      windowView.getFontRenderer();
      textFieldComponent.isHovered(d, d2);
      Color color = this.handler.getWindowColor(textFieldComponent.getWindow());
      double x = textFieldComponent.getX();
      double y = textFieldComponent.getY();
      double width = textFieldComponent.getWidth();
      double height = textFieldComponent.getHeight();
      renderer.drawRectangle(x, y, width, height, ColorUtils.transparency(Color.LIGHT_GRAY.getRGB(), 0.1F));
      if (textFieldComponent.isFocused()) {
         renderer.drawRectangleOutline(x, y, width, height, 1.0F, color.getRGB());
      }

      textFieldComponent.renderContent(d, d2, windowView);
   }

   @Override
   public void renderButton(ButtonComponent buttonComponent, double d, double d2, WindowView windowView) {
      IRenderer2D renderer = windowView.getRenderer();
      IFontRenderer font = windowView.getFontRenderer();
      boolean flag = buttonComponent.isEnabled() && buttonComponent.isHovered(d, d2);

      boolean flag2 = flag;
      if (!flag2) {
         buttonComponent.setPressed(false);
      }

      if (buttonComponent.isEnabled() && !buttonComponent.isPressed()) {
         flag = false;
      } else {
         flag = true;
      }

      boolean flag3 = flag;
      Color color = this.handler.getWindowColor(buttonComponent.getWindow());
      double x = buttonComponent.getX();
      double y = buttonComponent.getY();
      double width = buttonComponent.getWidth();
      double height = buttonComponent.getHeight();
      renderer.drawRectangle(x, y, width, height, ColorUtils.transparency(flag2 ? Color.DARK_GRAY.getRGB() : 0, 0.35F));
      renderer.drawLine(x, y, x, y + height, 1.0F, flag3 ? color.darker().darker().getRGB() : color.brighter().getRGB());
      renderer.drawLine(x, y, x + width, y, 1.0F, flag3 ? color.darker().darker().getRGB() : color.brighter().getRGB());
      renderer.drawLine(x + width, y, x + width, y + height, 1.0F, flag3 ? color.brighter().getRGB() : color.darker().getRGB());
      renderer.drawLine(x, y + height, x + width, y + height, 1.0F, flag3 ? color.brighter().getRGB() : color.darker().getRGB());
      font.drawString(
         buttonComponent.getName(),
         x + width / 2.0 - font.getStringWidth(buttonComponent.getName()) / 2.0,
         y + height / 2.0 - font.getFontHeight() / 2.0 + 1.0,
         buttonComponent.isEnabled() ? -1 : Color.LIGHT_GRAY.getRGB()
      );
   }

   @Override
   public void renderListItem(ListItemContent listItemContent, double d, double d2, WindowView windowView) {
      IRenderer2D renderer = windowView.getRenderer();
      IFontRenderer font = windowView.getFontRenderer();
      boolean flag = listItemContent.isSelected();
      Color color = this.handler.getWindowColor(listItemContent.getWindow());
      double x = listItemContent.getX();
      double y = listItemContent.getY();
      double width = listItemContent.getWidth();
      double height = listItemContent.getHeight();
      if (flag) {
         renderer.drawRectangle(x, y, width, height, color.getRGB());
      }

      if (windowView instanceof ListView$ListItemView) {
         ListView$ListItemView listItemView;
         ListView listView = (listItemView = (ListView$ListItemView)windowView).getListView();
         double d3 = x + 2.0;

         for (Iterator it = listView.getColumns().iterator(); it.hasNext(); ) {
            ListView$Column column = (ListView$Column)it.next();
            String str = listItemContent.getAsString(column);
            double d4 = listView.getColumnWidth(column);
            if (font.getStringWidth(str) > d4 - 10.0) {
               double d5 = font.getStringWidth("...");
               str = font.trimStringToWidth(str, d4 - d5 - 6.0) + "...";
            }

            font.drawString(str, d3, y + 1.0, -1);
            d3 += d4;
         }
      }
   }

   @Override
   public boolean handleMouseClicked(WindowContent windowContent, double d, double d2, int n, WindowView windowView) {
      if (windowContent instanceof ComboBoxComponent comboBoxComponent) {
         if (windowView.getWindow().isFocused() && this.parentHandler.hoveredComboBox != null && this.parentHandler.hoveredComboBox == comboBoxComponent) {
            boolean flag = !comboBoxComponent.isOpen();

            comboBoxComponent.setOpen(flag);
            this.parentHandler.openComboBox = comboBoxComponent.isOpen() ? comboBoxComponent : null;
            return true;
         }

         comboBoxComponent.setOpen(false);
      }

      return super.handleMouseClicked(windowContent, d, d2, n, windowView);
   }

   public WindowContentHandler(ClassicWindowHandler classicWindowHandler, ClassicWindowHandler classicWindowHandler2) {
      this.parentHandler = classicWindowHandler;
      this.handler = classicWindowHandler2;
   }

   @Override
   public void renderComboBox(ComboBoxComponent comboBoxComponent, double d, double d2, WindowView windowView) {
      IRenderer2D renderer = windowView.getRenderer();
      IFontRenderer font = windowView.getFontRenderer();
      Color color = this.handler.getWindowColor(comboBoxComponent.getWindow());
      comboBoxComponent.setHeight(font.getFontHeight() + 2.0);
      double x = comboBoxComponent.getX();
      double y = comboBoxComponent.getY();
      double d3 = comboBoxComponent.getWidth() + 12.0 + 2.0;
      double height = comboBoxComponent.getHeight();
      boolean flag = d >= x && d <= x + d3 && d2 >= y && d2 <= y + height;

      if (flag) {
         this.parentHandler.hoveredComboBox = comboBoxComponent;
      }

      boolean flag2 = comboBoxComponent.isOpen();
      byte b;
      boolean flag3;
      if (flag) {
         b = -1;
         flag3 = flag;
      } else {
         b = 0;
         flag3 = flag;
      }

      renderer.drawOutlinedRectangle(x, y, d3, height, 1.0F, ColorUtils.transparency(b, flag3 ? 0.1F : 0.35F), color.getRGB());
      double d4 = x + d3 - 6.0;
      double d5 = y + height / 2.0;
      double d6;
      Color color2;
      if (flag2) {
         d6 = 180.0;
         color2 = color;
      } else {
         d6 = 0.0;
         color2 = color;
      }

      renderer.drawTriangle(d4, d5, 6.0, d6, color2.getRGB());
      font.drawString(comboBoxComponent.getSelectedOption(), x + 2.0, y + 2.0, -1);
   }

   @Override
   public void renderCheckBox(CheckBoxComponent checkBoxComponent, double d, double d2, WindowView windowView) {
      IRenderer2D renderer = windowView.getRenderer();
      IFontRenderer font = windowView.getFontRenderer();
      boolean flag = checkBoxComponent.isHovered(d, d2);
      Color color = this.handler.getWindowColor(checkBoxComponent.getWindow());
      double x = checkBoxComponent.getX();
      double y = checkBoxComponent.getY();
      double size = checkBoxComponent.getSize();
      if (flag) {
         renderer.drawRectangle(x, y, size, size, ColorUtils.transparency(-1, 0.1F));
      }

      renderer.drawRectangleOutline(x, y, size, size, 1.0F, color.getRGB());
      if (checkBoxComponent.getValue()) {
         renderer.drawLine(x + size / 4.0 - 0.5, y + size / 2.0, x + size / 2.0 - 0.5, y + size - 2.0, 2.0F, color.getRGB());
         renderer.drawLine(x + size / 2.0 - 0.5, y + size - 2.0, x + size - 2.0 - 0.5, y + 2.0, 2.0F, color.getRGB());
      }

      if (!checkBoxComponent.getLabel().isBlank()) {
         font.drawString(checkBoxComponent.getLabel(), x + size + 2.0, y + size / 2.0 - font.getFontHeight() / 2.0, -1);
      }
   }

   @Override
   public void handleRenderContent(WindowContent windowContent, double d, double d2, WindowView windowView) {
      super.handleRenderContent(windowContent, d, d2, windowView);
   }
}
