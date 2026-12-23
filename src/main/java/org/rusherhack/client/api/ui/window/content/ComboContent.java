package org.rusherhack.client.api.ui.window.content;

import it.unimi.dsi.fastutil.Pair;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.component.TextFieldComponent;
import org.rusherhack.client.api.ui.window.view.WindowView;

public final class ComboContent extends WindowContent {
   private final List<Pair<WindowContent, ComboContent$AnchorSide>> contents = new ArrayList<>();
   private WindowView windowView;

   @Override
   public void mouseReleased(double d, double d2, int n) {

      for (Iterator it = this.contents.iterator(); it.hasNext(); ) {
         ((WindowContent)((Pair)it.next()).left()).mouseReleased(d, d2, n);
      }
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      Iterator it = this.contents.iterator();

      while (it.hasNext()) {
         if (((WindowContent)((Pair)it.next()).left()).mouseScrolled(d, d2, d3)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public double getWidth() {
      return this.windowView != null ? this.windowView.getViewWidth() - 1.0 : 0.0;
   }

   @Override
   public boolean charTyped(char ch) {
      Iterator it = this.contents.iterator();

      while (it.hasNext()) {
         if (((WindowContent)((Pair)it.next()).left()).charTyped(ch)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void renderContent(double d, double d2, WindowView windowView2) {
      this.windowView = windowView2;
      double d3 = 0.0;
      double d4 = 0.0;
      double width = this.getWidth();
      double width2 = this.getWidth();
      int n = 0;
      Iterator it = this.contents.iterator();

      while (it.hasNext()) {
         Pair pair;
         if (!((pair = (Pair)it.next()).left() instanceof TextFieldComponent)) {
            width2 -= ((WindowContent)pair.left()).getWidth() + 2.0;
         } else {
            n++;
         }
      }

      double d5 = width2 / n;

      for (Iterator it2 = this.contents.iterator(); it2.hasNext(); ) {
         Pair pair2;
         WindowContent windowContent = (WindowContent)(pair2 = (Pair)it2.next()).left();
         ComboContent$AnchorSide anchorSide = (ComboContent$AnchorSide)pair2.right();
         if (windowContent instanceof TextFieldComponent) {
            TextFieldComponent textFieldComponent;
            (textFieldComponent = (TextFieldComponent)windowContent).setWidth(d5);
         }

         double width3 = windowContent.getWidth();
         double height = windowContent.getHeight();
         WindowContent windowContent2;
         if (anchorSide == ComboContent$AnchorSide.LEFT) {
            windowContent2 = windowContent;
            windowContent.setX(this.x + d3);
            d3 += width3 + 2.0;
         } else {
            windowContent2 = windowContent;
            windowContent.setX(this.x + this.getWidth() - d4 - width3);
            d4 += width3 + 2.0;
         }

         windowContent2.setY(this.y + this.getHeight() / 2.0 - height / 2.0);
         width -= width3 + 2.0;
         RusherHackAPI.getWindowManager().getWindowHandler().getContentHandler().handleRenderContent(windowContent, d, d2, windowView2);
      }
   }

   @Override
   public double getHeight() {
      int n = 0;
      Iterator it = this.contents.iterator();

      while (it.hasNext()) {
         double d;
         if ((d = ((WindowContent)((Pair)it.next()).left()).getHeight()) > n) {
            n = (int)d;
         }
      }

      return n;
   }

   public void addContent(WindowContent windowContent, ComboContent$AnchorSide anchorSide) {
      this.contents.add(Pair.of(windowContent, anchorSide));
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      Iterator it = this.contents.iterator();

      while (it.hasNext()) {
         Pair pair = (Pair)it.next();
         if (RusherHackAPI.getWindowManager()
            .getWindowHandler()
            .getContentHandler()
            .handleMouseClicked((WindowContent)pair.left(), d, d2, n, this.windowView)) {
            return true;
         }
      }

      return false;
   }

   public ComboContent(Window window) {
      super(window);
   }

   public void addContent(WindowContent windowContent) {
      this.addContent(windowContent, ComboContent$AnchorSide.LEFT);
   }

   public List<Pair<WindowContent, ComboContent$AnchorSide>> getContents() {
      return this.contents;
   }

   @Override
   public void unfocus() {

      for (Iterator it = this.contents.iterator(); it.hasNext(); ) {
         ((WindowContent)((Pair)it.next()).left()).unfocus();
      }
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      Iterator it = this.contents.iterator();

      while (it.hasNext()) {
         if (((WindowContent)((Pair)it.next()).left()).keyTyped(n, n2, n3)) {
            return true;
         }
      }

      return false;
   }
}
