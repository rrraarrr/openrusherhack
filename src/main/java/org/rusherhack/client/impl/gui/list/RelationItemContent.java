package org.rusherhack.client.impl.gui.list;
import org.rusherhack.client.impl.gui.window.RelationsWindow;

import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.ui.window.content.ListItemContent;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.ListView$Column;
import org.rusherhack.client.api.utils.objects.PlayerRelation;

public final class RelationItemContent extends ListItemContent {
   final PlayerRelation playerRelation;

   public RelationItemContent(RelationsWindow relationsWindow, PlayerRelation playerRelation2, ListView listView) {
      super(relationsWindow, listView);
      this.playerRelation = playerRelation2;
      super.contextMenu.add(new ContextAction("Delete", () -> RusherHackClient.rusherHackClient.getRelationManager().removeFriend(this.playerRelation.username())));
   }

   @Override
   public String getAsString(ListView$Column column) {
      return column.getName().equalsIgnoreCase("username") ? this.playerRelation.username() : "null";
   }
}
