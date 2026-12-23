package org.rusherhack.client.impl.gui.list;
import org.rusherhack.client.impl.gui.window.NewRelationPopup;
import org.rusherhack.client.impl.gui.window.RelationsWindow;

import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.ui.window.view.ListView;

public final class RelationsListView extends ListView<RelationItemContent> {
   public final RelationsWindow relationsWindow;

   public RelationsListView(RelationsWindow relationsWindow2, String str, Window window, List list) {
      super(str, window, list);
      this.relationsWindow = relationsWindow2;
      this.addColumn("Username");
      boolean flag = list == relationsWindow2.relationItemContentList2;

      this.setContextMenu(
         List.of(
            new ContextAction(
               String.format("New %s", new Object[]{flag ? "Friend" : "Enemy"}),
               () -> RusherHackAPI.getWindowManager().popupWindow(new NewRelationPopup(this.relationsWindow, flag))
            )
         )
      );
      this.setDeleteCallback(a -> {
         RelationItemContent relationItemContent = a;
         if (flag) {
            RusherHackClient.rusherHackClient.getRelationManager().removeFriend(relationItemContent.playerRelation.username());
         } else {
            RusherHackClient.rusherHackClient.getRelationManager().removeEnemy(relationItemContent.playerRelation.username());
         }
      });
   }
}
