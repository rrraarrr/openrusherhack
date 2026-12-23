package org.rusherhack.client.api.ui.window.content.component;

import java.util.function.Consumer;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.ui.window.view.WindowView;

public final class CheckBoxComponent extends WindowContent {
   public Consumer<Boolean> valueConsumer;
   public boolean value;
   public String label;
   public final double size;

   public boolean getValue() {
      return this.value;
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      return false;
   }

   public void setLabel(String str) {
      this.label = str;
   }

   @Override
   public double getHeight() {
      return this.size;
   }

   public CheckBoxComponent(Window window, double d, String str, boolean flag) {
      this(window, d, str, flag, null);
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      return false;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHovered(d, d2) && n == 0) {
         boolean flag = !this.getValue();

         this.setValue(flag);
         if (this.valueConsumer != null) {
            this.valueConsumer.accept(this.getValue());
         }
      }

      return false;
   }

   public void setValueConsumer(Consumer<Boolean> consumer) {
      this.valueConsumer = consumer;
   }

   @Override
   public boolean charTyped(char ch) {
      return false;
   }

   public CheckBoxComponent(Window window, String str, boolean flag) {
      this(window, 12.0, str, flag, null);
   }

   public double getSize() {
      return this.size;
   }

   @Override
   public double getWidth() {
      return this.size + 2.0 + this.getFontRenderer().getStringWidth(this.label);
   }

   public String getLabel() {
      return this.label;
   }

   public CheckBoxComponent(Window window, double d, String str, boolean flag, Consumer<Boolean> consumer) {
      super(window);
      this.size = d;
      this.label = str;
      this.value = flag;
      this.valueConsumer = consumer;
   }

   @Override
   public void renderContent(double d, double d2, WindowView windowView) {
   }

   public void setValue(boolean flag) {
      this.value = flag;
   }
}
