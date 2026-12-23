package org.rusherhack.client.impl.gui.list;
import org.rusherhack.client.impl.gui.window.AltManagerWindow;
import org.rusherhack.client.impl.auth.AuthenticationPopup;

import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.system.IWindowManager;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.ui.window.view.ListView;

public final class AltsListView extends ListView<AltItemContent> {
   public final AltManagerWindow altManagerWindow;

   public AltsListView(AltManagerWindow altManagerWindow2, String str, List list) {
      super(str, altManagerWindow2, list);
      this.altManagerWindow = altManagerWindow2;

      this.addColumn("Name");
      this.addColumn("Last Used");
      this.setDeleteCallback(a -> {
         RusherHackClient.rusherHackClient.getAltManager().removeAlt(a.account);
         this.altManagerWindow.markDirty();
      });
      this.setContextMenu(List.of(new ContextAction("New", () -> {
         IWindowManager windowManager = RusherHackAPI.getWindowManager();
         windowManager.popupWindow(new AuthenticationPopup(this.altManagerWindow, super.contentList == this.altManagerWindow.altItemContentList));
      })));
   }
}
