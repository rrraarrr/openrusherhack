package org.rusherhack.client.api.ui.window;

import org.rusherhack.client.api.ui.window.content.ListItemContent;
import org.rusherhack.client.api.ui.window.content.WindowContent;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.content.component.CheckBoxComponent;
import org.rusherhack.client.api.ui.window.content.component.ComboBoxComponent;
import org.rusherhack.client.api.ui.window.content.component.TextFieldComponent;
import org.rusherhack.client.api.ui.window.view.WindowView;

public abstract class WindowContentHandlerBase {
   public abstract void renderComboBox(ComboBoxComponent comboBoxComponent, double d, double d2, WindowView windowView);

   public void handleRenderContent(WindowContent windowContent, double d, double d2, WindowView windowView) {
      if (windowContent instanceof ButtonComponent buttonComponent) {
         this.renderButton(buttonComponent, d, d2, windowView);
      } else if (windowContent instanceof CheckBoxComponent checkBoxComponent) {
         this.renderCheckBox(checkBoxComponent, d, d2, windowView);
      } else if (windowContent instanceof ComboBoxComponent comboBoxComponent) {
         this.renderComboBox(comboBoxComponent, d, d2, windowView);
      } else if (windowContent instanceof TextFieldComponent textFieldComponent) {
         this.renderTextField(textFieldComponent, d, d2, windowView);
      } else if (windowContent instanceof ListItemContent listItemContent) {
         this.renderListItem(listItemContent, d, d2, windowView);
      } else {
         windowContent.renderContent(d, d2, windowView);
      }
   }

   public abstract void renderButton(ButtonComponent buttonComponent, double d, double d2, WindowView windowView);

   public abstract void renderCheckBox(CheckBoxComponent checkBoxComponent, double d, double d2, WindowView windowView);

   public boolean handleMouseClicked(WindowContent windowContent, double d, double d2, int n, WindowView windowView) {
      return windowContent.mouseClicked(d, d2, n);
   }

   public abstract void renderTextField(TextFieldComponent textFieldComponent, double d, double d2, WindowView windowView);

   public abstract void renderListItem(ListItemContent listItemContent, double d, double d2, WindowView windowView);
}
