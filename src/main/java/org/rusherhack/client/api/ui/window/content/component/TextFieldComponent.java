package org.rusherhack.client.api.ui.window.content.component;

import java.awt.Color;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.client.api.utils.objects.TextField;
import org.rusherhack.core.utils.Timer;

public class TextFieldComponent extends WindowContent {
   private Consumer<String> returnCallback;
   private final Timer timer2;
   public final TextField textField = new TextField();
   public boolean focused = false;
   private boolean cursorVisible;
   private final boolean passwordMode;
   private final double heightMultiplier;
   private final Timer timer = new Timer();
   private String label;
   private double width;

   public TextField getTextField() {
      return this.textField;
   }

   @Override
   public double getHeight() {
      return this.getFontRenderer().getFontHeight() * this.heightMultiplier;
   }

   public void setWidth(double d2) {
      this.width = d2;
   }

   public String getLabel() {
      return this.label;
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      if (!this.isFocused() || !this.timer.passed(200.0)) {
         return false;
      } else if (n == 257 && this.returnCallback != null) {
         this.returnCallback.accept(this.getValue());
         return true;
      } else {
         return this.textField.keyTyped(n, n2, n3);
      }
   }

   @Override
   public double getWidth() {
      return this.width;
   }

   @Override
   public void renderContent(double d2, double d3, WindowView windowView) {
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      double d4 = super.x + 2.0;
      double d5 = super.y + 0.5 + font.getFontHeight() * (this.heightMultiplier - 1.0) / 2.0;
      String str = this.getDisplayValue();
      double d6 = d4 - 1.0;
      renderer.scissorBox(super.x, super.y, this.getWidth(), this.getHeight());
      TextFieldComponent textFieldComponent;
      if (str.isEmpty()) {
         textFieldComponent = this;
         font.drawString(this.label, d4, d5, Color.GRAY.getRGB());
      } else {
         double d7;
         if (this.isFocused() && !this.textField.getHighlighted().isEmpty()) {
            String str2 = this.getDisplayValue().substring(0, this.textField.getHighlightStartPos());
            String str3 = this.getDisplayValue().substring(this.textField.getHighlightStartPos(), this.textField.getHighlightEndPos());
            String str4 = this.getDisplayValue().substring(this.textField.getHighlightEndPos());
            double d8 = d6 + font.getStringWidth(str2);
            double d9 = font.getStringWidth(str3);
            double d10 = font.getFontHeight();
            renderer.drawRectangle(d8, d5, d9, d10, -1);
            font.drawString(str4, font.drawString(str3, font.drawString(str2, d4, d5, -1), d5, 0), d5, -1);
            d7 = d6;
         } else {
            font.drawString(str, d4, d5, -1);
            d7 = d6;
         }

         d6 = d7 + font.getStringWidth(str.substring(0, this.textField.getCursorPosition()));
         textFieldComponent = this;
      }

      if (textFieldComponent.timer2.passed(500.0)) {
         boolean flag = !this.cursorVisible;

         this.cursorVisible = flag;
         this.timer2.reset();
      }

      if (this.focused && this.cursorVisible) {
         double d11 = font.getFontHeight();
         renderer.drawRectangle(d6, d5, 1.0, d11, -1);
      }

      renderer.popScissorBox();
   }

   public void setFocused(boolean flag) {
      if (this.focused = flag) {
         this.timer.reset();
      }
   }

   public void setValue(String str) {
      this.textField.reset();
      this.textField.insertText(str);
   }

   public TextFieldComponent(Window window, String str, double d2) {
      this(window, str, d2, false);
   }

   public TextFieldComponent(Window window, String str, double d2, boolean flag) {
      super(window);
      this.timer2 = new Timer();
      this.cursorVisible = false;
      this.returnCallback = a -> this.focused = false;
      this.label = str;
      this.width = d2;
      this.heightMultiplier = 1.25;
      this.passwordMode = flag;
   }

   public String getValue() {
      return this.textField.getDisplayText();
   }

   @Override
   public boolean mouseClicked(double d2, double d3, int n) {
      if (this.isHovered(d2, d3)) {
         this.setFocused(true);
         return true;
      } else {
         this.setFocused(false);
         return false;
      }
   }

   public void setCharacterFilter(Predicate<Character> predicate) {
      this.textField.setCharacterFilter(predicate);
   }

   @Override
   public void unfocus() {
      this.focused = false;
   }

   public void setLabel(String str) {
      this.label = str;
   }

   @Override
   public boolean mouseScrolled(double d2, double d3, double d4) {
      return false;
   }

   @Override
   public boolean charTyped(char ch) {
      if (this.isFocused() && this.timer.passed(200.0)) {
         boolean flag;
         if (flag = this.textField.charTyped(ch)) {
            this.timer2.reset();
            this.cursorVisible = false;
         }

         return flag;
      } else {
         return false;
      }
   }

   public boolean isFocused() {
      return this.focused;
   }

   public void setReturnCallback(Consumer<String> consumer) {
      this.returnCallback = consumer;
   }

   public String getDisplayValue() {
      return this.passwordMode ? this.textField.getDisplayText().replaceAll(".", "*") : this.textField.getDisplayText();
   }

   public TextFieldComponent(Window window, double d2) {
      this(window, "", d2);
   }
}
