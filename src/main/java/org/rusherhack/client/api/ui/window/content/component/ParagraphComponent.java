package org.rusherhack.client.api.ui.window.content.component;

import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.view.WindowView;

public class ParagraphComponent extends TextComponent {
   public double heightCache;
   public int color;
   public double lineSpacing = 1.0;
   public WindowView parent;

   public void setLineSpacing(double d) {
      this.lineSpacing = d;
   }

   public void setColor(int n) {
      this.color = n;
   }

   @Override
   public double getHeight() {
      return this.heightCache;
   }

   public ParagraphComponent(Window window, String str) {
      this(window, str, 1.0);
   }

   @Override
   public void renderContent(double d, double d2, WindowView windowView) {
      this.parent = windowView;
      this.heightCache = this.getFontRenderer().drawWrappedText(this.getText(), super.x, super.y, this.color, this.getWidth(), this.lineSpacing);
   }

   @Override
   public double getWidth() {
      return this.parent != null ? this.parent.getViewWidth() : this.getWindow().getRootView().getViewWidth();
   }

   public void updateHeight() {
      this.heightCache = this.getFontRenderer().splitString(this.getText(), this.getWidth()).size() * this.getFontRenderer().getFontHeight() * this.lineSpacing;
   }

   public ParagraphComponent(Window window, String str, double d) {
      super(window, str);
      this.heightCache = 9.0;
      this.color = -1;
      this.lineSpacing = d;
   }

   public ParagraphComponent(Window window) {
      super(window);
      this.heightCache = 9.0;
      this.color = -1;
   }
}
