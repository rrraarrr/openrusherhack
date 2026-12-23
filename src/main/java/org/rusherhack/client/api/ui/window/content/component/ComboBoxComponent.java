package org.rusherhack.client.api.ui.window.content.component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.ui.window.view.WindowView;

public final class ComboBoxComponent extends WindowContent {
   private boolean open;
   private final ArrayList<String> options = new ArrayList<>();
   private String selected = null;
   private double height;
   private Consumer<String> callback;

   @Override
   public void renderContent(double d, double d2, WindowView windowView) {
   }

   public void setHeight(double d) {
      this.height = d;
   }

   public void setOpen(boolean flag) {
      this.open = flag;
   }

   public boolean isOpen() {
      return this.open;
   }

   public List<String> getOptions() {
      return this.options;
   }

   public ComboBoxComponent(Window window, String... strings) {
      this(window, strings, null);
   }

   public void setCallback(Consumer<String> consumer) {
      this.callback = consumer;
   }

   @Override
   public void unfocus() {
      this.setOpen(false);
   }

   public ComboBoxComponent(Window window, Enum<?> enumVal) {
      this(window, (String[])Arrays.stream((Enum[])enumVal.getClass().getEnumConstants()).map(Enum::name).toArray(), null);
   }

   public Consumer<String> getCallback() {
      return this.callback;
   }

   @Override
   public double getHeight() {
      return this.height;
   }

   @Override
   public double getWidth() {
      double d = 0.0;

      for (String str : this.options) {
         double d2;
         if ((d2 = this.getFontRenderer().getStringWidth(str)) > d) {
            d = d2;
         }
      }

      return d;
   }

   @Override
   public boolean charTyped(char ch) {
      return false;
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      return false;
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      return false;
   }

   public String getSelected() {
      return this.selected != null ? this.selected : this.options.get(0);
   }

   public ComboBoxComponent(Window window, String[] strings, Consumer<String> consumer) {
      super(window);
      this.open = false;
      this.options.addAll(Arrays.asList(strings));
      this.selected = strings[0];
      this.height = 12.0;
      this.callback = consumer;
   }

   public String getSelectedOption() {
      return this.getSelected();
   }

   public void setSelected(String str) {
      Iterator it = this.options.iterator();

      ComboBoxComponent comboBoxComponent;
      while (true) {
         if (it.hasNext()) {
            String str2;
            if (!(str2 = (String)it.next()).equalsIgnoreCase(str)) {
               continue;
            }

            str = str2;
            comboBoxComponent = this;
            break;
         }

         comboBoxComponent = this;
         break;
      }

      if (comboBoxComponent.options.contains(str)) {
         this.selected = str;
         if (this.getCallback() != null) {
            this.getCallback().accept(this.getSelectedOption());
         }
      }
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      return false;
   }
}
