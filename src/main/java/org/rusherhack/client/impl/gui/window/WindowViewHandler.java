package org.rusherhack.client.impl.gui.window;

import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.api.feature.window.ResizeableWindow;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.window.WindowViewHandlerBase;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.ListView$Column;
import org.rusherhack.client.api.ui.window.view.ScrollableView;
import org.rusherhack.client.api.ui.window.view.TabbedView;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.client.api.utils.objects.Scrollbar;
import org.rusherhack.core.utils.ColorUtils;

public final class WindowViewHandler extends WindowViewHandlerBase {
   public final ClassicWindowHandler classicWindowHandler;

   public double renderScrollbar(ScrollableView scrollableView, Scrollbar scrollbar, double d, double d2) {
      IRenderer2D renderer = super.windowHandler.getRenderer();
      Color color = super.windowHandler.getWindowColor(scrollableView.getWindow());
      double d3 = scrollableView.getX() + scrollableView.getWidth() - 10.0;
      double y = scrollableView.getY();
      renderer.drawOutlinedRectangle(d3, y, 10.0, scrollableView.getHeight() - 1.0, 1.5F, ColorUtils.transparency(0, 0.25F), 0);
      if (scrollableView.canScroll()) {
         double d4 = d3 + 1.0;
         double d5 = y + 1.0 + scrollbar.getRenderOffset(scrollableView.getHeight(), scrollableView.getContentHeight(), scrollableView.getHeight() - 3.0);
         double d6 = scrollbar.getRenderHeight(scrollableView.getHeight(), scrollableView.getContentHeight(), scrollableView.getHeight() - 3.0);
         boolean flag = scrollableView.isHovered(d, d2) && d >= d4 && d <= d4 + 8.0 && d2 >= d5 && d2 <= d5 + d6;

         int n = scrollableView.isDraggingScrollbarGrip() ? color.darker().getRGB() : (flag ? color.brighter().getRGB() : color.getRGB());
         renderer.drawRectangle(d4, d5, 8.0, d6, n);
      }

      return 10.0;
   }

   @Override
   public void handleRenderViewContent(WindowView windowView, double d, double d2) {
      IRenderer2D renderer = windowView.getRenderer();
      IFontRenderer font = windowView.getFontRenderer();
      Color color = this.classicWindowHandler.getWindowColor(windowView.getWindow());
      double x = windowView.getX();
      double y = windowView.getY();
      if (windowView instanceof ListView) {
         ListView listView;
         ListView listView2 = listView = (ListView)windowView;
         renderer.drawRectangleOutline(x, y, listView.getWidth(), listView.getHeight(), 1.0F, 0);
         double d3 = x;
         Iterator it = listView2.getColumns().iterator();

         while (it.hasNext()) {
            ListView$Column column;
            String name = (column = (ListView$Column)it.next()).getName();
            double d4 = listView.getColumnWidth(column);
            boolean flag = listView.isHovered(d, d2) && d >= d3 && d <= d3 + d4 && d2 >= y && d2 <= y + 12.0;

            if (flag) {
               this.classicWindowHandler.hoveredColumn = column;
            }

            if (listView.getSortColumn() != null && listView.getSortColumn().equals(column)) {
               double d5 = d3 + d4 - 3.0 - 2.0;
               double d6 = y + 6.0;
               boolean flag2 = listView.isSortAscending();
               renderer.drawOutlinedTriangle(d5, d6, 6.0, flag2 ? 0.0 : 180.0, 0.5F, color.getRGB(), Color.BLACK.getRGB());
            }

            renderer.drawOutlinedRectangle(d3, y, d4, 12.0, 0.7F, ColorUtils.transparency(0, 0.3F), Color.BLACK.getRGB());
            font.drawString(name, d3 + 2.0, y + 2.0, -1);
            d3 += d4;
         }

         listView.getItemView().setX(x);
         listView.getItemView().setY(y + 12.0);
         listView.getItemView().setViewWidth(listView.getWidth());
         listView.getItemView().setViewHeight(listView.getHeight() - 12.0);
         super.handleRenderViewContent(listView, d, d2);
      } else if (!(windowView instanceof TabbedView)) {
         if (windowView instanceof ScrollableView) {
            ScrollableView scrollableView;
            ScrollableView scrollableView2 = scrollableView = (ScrollableView)windowView;
            Scrollbar scrollbar = scrollableView2.getScrollbar();
            if (scrollableView2.isDraggingScrollbarGrip()) {
               double d7 = scrollableView.getY() + 1.0 + scrollbar.getRenderOffset(scrollableView.getHeight(), scrollableView.getContentHeight(), scrollableView.getHeight() - 3.0);
               double d8 = (float)(scrollableView.getContentHeight() / (scrollableView.getHeight() - 3.0));
               double d9 = (d2 - d7 - scrollableView.dragDeltaY) * d8;
               scrollbar.scroll(d9, false);
               scrollbar.clamp(true, 0.0, scrollableView.getContentHeight() - scrollableView.getHeight() + 3.0);
            }

            double d10 = this.renderScrollbar(scrollableView, scrollbar, d, d2) + 0.5;
            scrollableView.setViewWidthModifier(-d10);
            renderer.scissorBox(scrollableView.getX(), scrollableView.getY(), scrollableView.getWidth() - d10, scrollableView.getHeight());
            super.handleRenderViewContent(scrollableView, d, d2);
            renderer.popScissorBox();
         } else {
            super.handleRenderViewContent(windowView, d, d2);
         }
      } else {
         TabbedView tabbedView;
         TabbedView tabbedView2 = tabbedView = (TabbedView)windowView;
         List list = tabbedView2.getTabs();
         WindowView windowView2;
         if ((windowView2 = tabbedView2.getActiveTabView()) == null && !list.isEmpty()) {
            tabbedView.setActiveTabView((WindowView)list.get(0));
         }

         int size = list.size();
         boolean flag3 = size == 1;

         boolean flag4 = !tabbedView.getContent().isEmpty();

         double d11 = x;
         double d12 = y;
         double width = tabbedView.getWidth();
         double d13 = tabbedView.getTabViewHeight();
         if (tabbedView.getWindow() instanceof ResizeableWindow && tabbedView.getWindow().getRootView().equals(tabbedView) && !flag4) {
            d13 -= 4.0;
         }

         if (!flag3) {
            double d14 = font.getFontHeight() + 4.0;
            double d15 = y + 1.0;
            d11++;
            d12 += d14 + 1.0;
            width -= 2.0;
            d13 -= d14 + 1.0;
            double d16 = x + 1.0;
            Iterator it2 = list.iterator();

            while (it2.hasNext()) {
               WindowView windowView3;
               String name2 = (windowView3 = (WindowView)it2.next()).getDisplayName();
               double d17 = font.getStringWidth(name2) + 4.0;
               boolean flag5 = tabbedView.isHovered(d, d2) && d >= d16 && d <= d16 + d17 && d2 >= d15 - 1.0 && d2 < d15 + d14;

               boolean flag6 = windowView3 == windowView2;

               if (flag5) {
                  this.classicWindowHandler.windowView = windowView3;
               }

               int n = flag6 ? color.getRGB() : (flag5 ? ColorUtils.transparency(color.getRGB(), 0.35F) : ColorUtils.transparency(color.getRGB(), 0.2F));
               renderer.drawRectangle(d16, d15, d17, d14, n);
               double d18 = d16 + 2.0;
               double d19 = d15 + 2.0;
               font.drawString(name2, d18, d19, -1);
               d16 += d17 + 2.0;
            }
         }

         if (windowView2 != null) {
            windowView2.setX(d11);
            windowView2.setY(d12);
            windowView2.setViewWidth(width);
            windowView2.setViewHeight(d13);
            renderer.scissorBox(d11, d12, width, d13);
            this.windowHandler.getContentHandler().handleRenderContent(windowView2, d, d2, tabbedView);
            renderer.popScissorBox();
         }

         renderer.drawRectangleOutline(d11, d12, width, d13, 0.7F, color.getRGB());
         renderer.scissorBox(tabbedView.getX(), tabbedView.getY(), tabbedView.getWidth(), tabbedView.getHeight());
         super.handleRenderViewContent(tabbedView, d, d2);
         renderer.popScissorBox();
      }
   }

   @Override
   public boolean handleViewMouseClicked(WindowView windowView, double d, double d2, int n) {
      if (windowView.isHovered(d, d2)) {
         if (windowView instanceof ScrollableView) {
            ScrollableView scrollableView;
            ScrollableView scrollableView2 = scrollableView = (ScrollableView)windowView;
            double d3 = scrollableView2.getX() + scrollableView.getWidth() - 10.0;
            double y = scrollableView.getY();
            double height = scrollableView2.getHeight();
            double d4 = scrollableView2.getContentHeight();
            if (scrollableView2.canScroll() && d >= d3 && d <= d3 + 10.0 && d2 >= y && d2 <= y + height) {
               Scrollbar scrollbar = scrollableView.getScrollbar();
               double d5 = d3 + 1.0;
               double d6 = y + 1.0 + scrollbar.getRenderOffset(height, d4, height - 2.0);
               double d7 = scrollbar.getRenderHeight(height, d4, height - 2.0);
               if (d >= d5 && d <= d5 + 8.0 && d2 >= d6 && d2 <= d6 + d7) {
                  scrollableView.setDraggingGrip(true, d2 - d6);
                  return true;
               }
            }
         } else {
            if (windowView instanceof TabbedView tabbedView && this.classicWindowHandler.windowView != null) {
               tabbedView.setActiveTabView(this.classicWindowHandler.windowView);
               return true;
            }

            if (windowView instanceof ListView listView && this.classicWindowHandler.hoveredColumn != null) {
               listView.sortByColumn(this.classicWindowHandler.hoveredColumn);
               return true;
            }
         }
      }

      boolean flag = false;
      TabbedView tabbedView2;
      WindowView windowView2;
      if (windowView instanceof TabbedView
         && (windowView2 = (tabbedView2 = (TabbedView)windowView).getActiveTabView()) != null
         && windowView2.isHovered(d, d2)
         && this.handleViewMouseClicked(windowView2, d, d2, n)) {
         flag = true;
      }

      for (WindowContent windowContent : windowView.getContent()) {
         if (super.windowHandler.getContentHandler().handleMouseClicked(windowContent, d, d2, n, windowView)) {
            flag = true;
         } else {
            if (n == 1 && windowContent.isHovered(d, d2) && windowContent.getContextMenu() != null) {
               this.classicWindowHandler.contextActionList.addAll(windowContent.getContextMenu());
            }
         }
      }

      if (windowView.isHovered(d, d2)) {
         if (n == 1 && windowView.getContextMenu() != null) {
            this.classicWindowHandler.contextActionList.addAll(windowView.getContextMenu());
         }
      }

      return flag;
   }

   public WindowViewHandler(ClassicWindowHandler classicWindowHandler2, ClassicWindowHandler classicWindowHandler3) {
      super(classicWindowHandler3);
      this.classicWindowHandler = classicWindowHandler2;
   }
}
