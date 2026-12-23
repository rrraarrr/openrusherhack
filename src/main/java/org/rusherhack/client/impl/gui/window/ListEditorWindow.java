package org.rusherhack.client.impl.gui.window;
import org.rusherhack.client.impl.gui.list.AvailableItemContent;
import org.rusherhack.client.impl.gui.list.AvailableItemsListView;
import org.rusherhack.client.impl.gui.list.SelectedItemContent;
import org.rusherhack.client.impl.gui.list.SelectedItemsListView;
import org.rusherhack.client.impl.gui.setting.ListSettingRow;
import org.rusherhack.client.impl.module.render.Search;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.window.ResizeableWindow;
import org.rusherhack.client.api.ui.window.content.ComboContent;
import org.rusherhack.client.api.ui.window.content.ComboContent$AnchorSide;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.content.component.TextFieldComponent;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.ListView$Column;
import org.rusherhack.client.api.ui.window.view.SimpleView;
import org.rusherhack.client.api.ui.window.view.SimpleView$Alignment;
import org.rusherhack.client.api.ui.window.view.SimpleView$VerticalAlignment;
import org.rusherhack.client.api.ui.window.view.SplitView;
import org.rusherhack.client.api.ui.window.view.TabbedView;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.core.setting.ListSetting;

public final class ListEditorWindow extends ResizeableWindow {
   private final List<SelectedItemContent> selectedItemContentList;
   private final AvailableItemsListView availableItemsListView;
   private final List<AvailableItemContent> availableItemContentList;
   private final SelectedItemsListView selectedItemsListView;
   private static final int DEFAULT_HEIGHT;
   private final WindowView windowView;
   public final ListSettingRow listSettingRow;
   public boolean dirty;
   private static final int DEFAULT_WIDTH;
   private final TextFieldComponent textFieldComponent;

   @Override
   public void onClose() {
      RusherHackAPI.getWindowManager().closePopup(this);
   }

   @Override
   public void tick() {
      if (this.dirty) {
         this.selectedItemContentList.clear();
         this.availableItemContentList.clear();
         String str = this.textFieldComponent.getValue();
         Iterator it = ((ListSetting)this.listSettingRow.getSetting()).getPossibleElements().iterator();

         label61:
         while (true) {
            for (Iterator it2 = it; it2.hasNext(); it2 = it) {
               Object obj = it.next();
               SelectedItemContent selectedItemContent = new SelectedItemContent(this, (ListView<SelectedItemContent>)obj, this.selectedItemsListView);
               if (!((ListSetting)this.listSettingRow.getSetting()).contains(obj)) {
                  if (str.isBlank()) {
                     this.selectedItemContentList.add(selectedItemContent);
                     continue label61;
                  }

                  for (ListView$Column column : this.selectedItemsListView.getColumns()) {
                     if (selectedItemContent.getAsString(column).toLowerCase().contains(str.toLowerCase())) {
                        this.selectedItemContentList.add(selectedItemContent);
                        continue label61;
                     }
                  }
                  continue label61;
               }
            }

            for (Object obj2 : (ListSetting)this.listSettingRow.getSetting()) {
               AvailableItemContent availableItemContent = new AvailableItemContent(this, (AvailableItemsListView)obj2, this.availableItemsListView);
               if (str.isBlank()) {
                  this.availableItemContentList.add(availableItemContent);
               } else {
                  for (ListView$Column column2 : this.availableItemsListView.getColumns()) {
                     if (availableItemContent.getAsString(column2).toLowerCase().contains(str.toLowerCase())) {
                        this.availableItemContentList.add(availableItemContent);
                        break;
                     }
                  }
               }
            }

            this.selectedItemsListView.resort();
            this.availableItemsListView.resort();
            this.dirty = false;
            break;
         }
      }

      super.tick();
   }

   public ListEditorWindow(ListSettingRow listSettingRow2) {
      super(
         ((ListSetting)ListSettingRow.getSettingForRow(listSettingRow2)).getDisplayString(),
         Globals.mc.getWindow().getGuiScaledWidth() / RusherHackAPI.getThemeManager().getWindowHandler().getScale() / 2.0F - 275.0F,
         Globals.mc.getWindow().getGuiScaledHeight() / RusherHackAPI.getThemeManager().getWindowHandler().getScale() / 2.0F - 200.0F,
         550.0,
         400.0
      );
      this.listSettingRow = listSettingRow2;
      this.dirty = true;
      this.selectedItemContentList = Collections.synchronizedList(new ArrayList<>());
      this.availableItemContentList = Collections.synchronizedList(new ArrayList<>());
      this.selectedItemsListView = new SelectedItemsListView(this, "Possible Elements", this, this.selectedItemContentList);
      this.availableItemsListView = new AvailableItemsListView(this, "Elements", this, this.availableItemContentList);
      this.textFieldComponent = new TextFieldComponent(this, "Search", 100.0);
      this.textFieldComponent.getTextField().setConsumer(a -> this.dirty = true);
      ComboContent comboContent;
      (comboContent = new ComboContent(this)).addContent(this.textFieldComponent);
      SimpleView simpleView;
      SimpleView simpleView2 = simpleView = new SimpleView(this, new ArrayList<>());
      simpleView2.setAlignment(SimpleView$Alignment.CENTER);
      simpleView2.setVerticalAlignment(SimpleView$VerticalAlignment.CENTER);
      ButtonComponent buttonComponent;
      (buttonComponent = new ButtonComponent(this, ">", () -> ((SelectedItemContent)this.selectedItemsListView.getSelectedItem()).onDoubleClick())).setPredicate(a2 -> {
         if (this.selectedItemsListView.getSelectedItem() != null) {
            return true;
         } else {
            return false;
         }
      });
      ButtonComponent buttonComponent2;
      (buttonComponent2 = new ButtonComponent(this, "<", () -> ((AvailableItemContent)this.availableItemsListView.getSelectedItem()).onDoubleClick())).setPredicate(a3 -> {
         if (this.availableItemsListView.getSelectedItem() != null) {
            return true;
         } else {
            return false;
         }
      });
      simpleView.add(buttonComponent);
      simpleView.add(buttonComponent2);
      SimpleView simpleView3 = new SimpleView(this, new ArrayList<>());
      SplitView splitView = new SplitView("split", this, this.selectedItemsListView, simpleView, 20.0, this.availableItemsListView);
      simpleView3.add(comboContent);
      simpleView3.add(splitView);
      ComboContent comboContent2 = new ComboContent(this);
      comboContent2.addContent(this.selectedItemsListView, ComboContent$AnchorSide.LEFT);
      comboContent2.addContent(this.availableItemsListView, ComboContent$AnchorSide.RIGHT);
      this.windowView = new TabbedView(this, List.of(simpleView3));
   }

   @Override
   public WindowView getRootView() {
      return this.windowView;
   }

   @Override
   public boolean shouldSerialize(boolean flag) {
      return false;
   }

   static {
      long[] longs = new long[]{4737992442437960230L, -6257831933695229552L};
      DEFAULT_WIDTH = (int)longs[0];
      DEFAULT_HEIGHT = (int)longs[1];
   }
}
