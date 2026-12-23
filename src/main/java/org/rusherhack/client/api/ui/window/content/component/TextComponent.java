package org.rusherhack.client.api.ui.window.content.component;

import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.ui.window.view.WindowView;

public class TextComponent extends WindowContent {
   public String text = "";

   public TextComponent(Window window, String str) {
      this(window, str, false);
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      return false;
   }

   @Override
   public void renderContent(double d, double d2, WindowView windowView) {
      this.getFontRenderer().drawString(this.getText(), super.x, super.y, -1);
   }

   @Override
   public double getHeight() {
      return this.getFontRenderer().getFontHeight();
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      return false;
   }

   public void setText(String str) {
      this.text = str;
   }

   @Override
   public double getWidth() {
      return this.getFontRenderer().getStringWidth(this.getText());
   }

   public String getText() {
      return this.text;
   }

   public TextComponent(Window window, String str, boolean flag) {
      super(window);
      this.text = str;
   }

   public TextComponent(Window window) {
      super(window);
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      return false;
   }

   @Override
   public boolean charTyped(char ch) {
      return false;
   }
}
