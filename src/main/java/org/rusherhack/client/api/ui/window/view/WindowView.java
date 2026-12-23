package org.rusherhack.client.api.ui.window.view;

import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.ui.window.WindowHandlerBase;
import org.rusherhack.client.api.ui.window.WindowViewHandlerBase;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.core.interfaces.INamed;

public abstract class WindowView extends WindowContent implements INamed {
   public double viewWidth;
   public double viewHeight;
   public List<? extends WindowContent> contentList;
   public String viewName;

   @Override
   public double getHeight() {
      return this.viewHeight;
   }

   public void setViewWidth(double d) {
      this.viewWidth = d;
   }

   public WindowView(String str, Window window, List<? extends WindowContent> list) {
      super(window);
      this.viewName = str;
      this.contentList = list;
   }

   public void remove(WindowContent windowContent) {
      this.getContent().remove(windowContent);
   }

   @Override
   public String getName() {
      return this.viewName;
   }

   public double getViewHeight() {
      return this.getHeight();
   }

   @Override
   public void tick() {

      for (Iterator it = this.contentList.iterator(); it.hasNext(); ) {
         ((WindowContent)it.next()).tick();
      }
   }

   public double getViewWidth() {
      return this.getWidth();
   }

   public WindowView(Window window, List<? extends WindowContent> list) {
      this("unnamed", window, list);
   }

   @Override
   public double getWidth() {
      return this.viewWidth;
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {

      for (Iterator it = this.contentList.iterator(); it.hasNext(); ) {
         ((WindowContent)it.next()).mouseReleased(d, d2, n);
      }
   }

   public void setViewHeight(double d) {
      this.viewHeight = d;
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      boolean flag = false;
      Iterator it = this.contentList.iterator();

      while (it.hasNext()) {
         if (((WindowContent)it.next()).mouseScrolled(d, d2, d3)) {
            flag = true;
         }
      }

      return flag;
   }

   public List<WindowContent> getContent() {
      return (List<WindowContent>)this.contentList;
   }

   @Override
   public void unfocus() {

      for (Iterator it = this.contentList.iterator(); it.hasNext(); ) {
         ((WindowContent)it.next()).unfocus();
      }
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      return this.getViewHandler().handleViewMouseClicked(this, d, d2, n);
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      boolean flag = false;
      Iterator it = this.contentList.iterator();

      while (it.hasNext()) {
         if (((WindowContent)it.next()).keyTyped(n, n2, n3)) {
            flag = true;
         }
      }

      return flag;
   }

   public void setContentList(List<? extends WindowContent> list) {
      this.contentList = list;
   }

   public abstract void renderViewContent(double d, double d2);

   @Override
   public boolean charTyped(char ch) {
      boolean flag = false;
      Iterator it = this.contentList.iterator();

      while (it.hasNext()) {
         if (((WindowContent)it.next()).charTyped(ch)) {
            flag = true;
         }
      }

      return flag;
   }

   public WindowViewHandlerBase getViewHandler() {
      return RusherHackAPI.getWindowManager().getWindowHandler().getViewHandler();
   }

   @Override
   public void renderContent(double d, double d2, WindowView windowView) {
      synchronized (this.getContent()) {
         IRenderer2D renderer;
         (renderer = this.getRenderer()).scissorBox(this.getX(), this.getY(), this.getWidth(), this.getHeight());
         this.getViewHandler().handleRenderViewContent(this, d, d2);
         renderer.popScissorBox();
      }
   }

   public void add(WindowContent windowContent) {
      this.getContent().add(windowContent);
   }

   public WindowHandlerBase getHandler() {
      return RusherHackAPI.getWindowManager().getWindowHandler();
   }
}
