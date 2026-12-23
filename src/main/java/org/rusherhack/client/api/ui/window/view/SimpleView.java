package org.rusherhack.client.api.ui.window.view;

import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.WindowContent;

public class SimpleView extends WindowView {
   public double topPadding;
   public double contentPadding;
   public double leftPadding;
   public SimpleView$Alignment horizontalAlignment = SimpleView$Alignment.LEFT;
   private double viewWidthModifier;
   public SimpleView$VerticalAlignment verticalAlignment = SimpleView$VerticalAlignment.TOP;

   public double getContentWidth() {
      double d = 0.0;
      Iterator it = this.contentList.iterator();

      while (it.hasNext()) {
         WindowContent windowContent;
         if ((windowContent = (WindowContent)it.next()).getWidth() > d) {
            d = windowContent.getWidth();
         }
      }

      return d;
   }

   public double getLeftOffset() {
      return 0.0;
   }

   public double getTopOffset() {
      return 0.0;
   }

   public void setAlignment(SimpleView$Alignment alignment) {
      this.horizontalAlignment = alignment;
   }

   public void setViewWidthModifier(double d) {
      this.viewWidthModifier = d;
   }

   public void setContentPadding(double d) {
      this.contentPadding = d;
   }

   public SimpleView(String str, Window window, List<? extends WindowContent> list) {
      super(str, window, list);
      this.topPadding = 2.0;
      this.leftPadding = 2.0;
      this.contentPadding = 1.0;
      this.viewWidthModifier = 0.0;
   }

   public double getContentHeight() {
      double d = 0.0;

      for (Iterator it = this.contentList.iterator(); it.hasNext(); ) {
         WindowContent windowContent = (WindowContent)it.next();
         d += windowContent.getHeight() + this.contentPadding;
      }

      return d;
   }

   public void setTopPadding(double d) {
      this.topPadding = d;
   }

   @Override
   public double getViewWidth() {
      return super.getViewWidth() + this.viewWidthModifier - this.leftPadding * 2.0 - this.getLeftOffset();
   }

   public SimpleView(Window window, List<? extends WindowContent> list) {
      super(window, list);
      this.topPadding = 2.0;
      this.leftPadding = 2.0;
      this.contentPadding = 1.0;
      this.viewWidthModifier = 0.0;
   }

   public void setLeftPadding(double d) {
      this.leftPadding = d;
   }

   @Override
   public void renderViewContent(double d, double d2) {

      double d3 = switch (this.verticalAlignment) {
         case TOP -> this.getTopOffset() + this.topPadding;
         case CENTER -> this.getViewHeight() / 2.0 - this.getContentHeight() / 2.0 - 1.0;
         case BOTTOM -> this.getViewHeight() - this.getContentHeight() - 1.0;
      };

      for (Iterator it = this.getContent().iterator(); it.hasNext(); ) {
         WindowContent windowContent = (WindowContent)it.next();
         double d4 = this.getX() + this.getLeftOffset() + this.leftPadding;
         WindowContent windowContent2;
         switch (this.horizontalAlignment) {
            case LEFT:
               windowContent2 = windowContent;
               windowContent.setX(d4);
               break;
            case CENTER:
               windowContent2 = windowContent;
               windowContent.setX(d4 + (this.getViewWidth() - windowContent.getWidth()) / 2.0);
               break;
            case RIGHT:
               windowContent.setX(d4 + this.getViewWidth() - windowContent.getWidth());
            default:
               windowContent2 = windowContent;
         }

         windowContent2.setY(this.getY() + d3);
         boolean flag = !(!(windowContent.getY() + windowContent.getHeight() < this.getY()) && !(windowContent.getY() > this.getY() + this.getHeight()));

         if (!flag) {
            if (windowContent instanceof WindowView windowView) {
               windowView.setViewWidth(this.getViewWidth());
               windowView.setViewHeight(this.getViewHeight() - d3);
            }

            this.getHandler().getContentHandler().handleRenderContent(windowContent, d, d2, this);
         }

         d3 += windowContent.getHeight() + this.contentPadding;
      }
   }

   @Override
   public double getViewHeight() {
      return super.getViewHeight() - this.topPadding * 2.0 - this.getTopOffset();
   }

   public void setVerticalAlignment(SimpleView$VerticalAlignment verticalAlignment2) {
      this.verticalAlignment = verticalAlignment2;
   }
}
