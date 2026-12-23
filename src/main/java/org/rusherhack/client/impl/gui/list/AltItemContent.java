package org.rusherhack.client.impl.gui.list;
import org.rusherhack.client.impl.gui.window.AltManagerWindow;
import org.rusherhack.client.impl.auth.AltAccount;

import java.util.ArrayList;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.ui.window.content.ListItemContent;
import org.rusherhack.client.api.ui.window.context.ContextAction;
import org.rusherhack.client.api.ui.window.view.ListView;
import org.rusherhack.client.api.ui.window.view.ListView$Column;

public final class AltItemContent extends ListItemContent {
   public final AltAccount account;

   @Override
   public String getAsString(ListView$Column column) {
      byte b;
      label24: {
         String str = column.getName().toLowerCase();
         byte b2 = -1;
         switch (str.hashCode()) {
            case 3373707:
               if (str.equals("name")) {
                  byte b3;
                  b = b3 = 0;
                  break label24;
               }
               break;
            case 1955165959:
               if (str.equals("last used")) {
                  b2 = 1;
               }
         }

         b = b2;
      }

      switch (b) {
         case 0:
            if (this.account.alias.contains("@")) {
               return "*email redacted*";
            }

            return this.account.alias;
         case 1:
            return AltAccount.simpleDateFormat.format(this.account.date);
         default:
            return "null";
      }
   }

   public AltItemContent(AltAccount altAccount, ListView<AltItemContent> listView) {
      super(AltManagerWindow.INSTANCE, listView);
      this.account = altAccount;
      ArrayList list = new ArrayList();
      list.add(new ContextAction("Login", () -> RusherHackClient.rusherHackClient.getAltManager().loginAsync(this.account)));
      list.add(new ContextAction("Delete", () -> RusherHackClient.rusherHackClient.getAltManager().removeAlt(this.account)));
      ContextAction contextAction = new ContextAction(this.account.favorite ? "Remove from favorites" : "Add to favorites", () -> { this.account.favorite = !this.account.favorite; AltManagerWindow.INSTANCE.markDirty(); });
      list.add(contextAction);
      this.setContextMenu(list);
   }

   @Override
   public void onDoubleClick() {
      RusherHackClient.rusherHackClient.getAltManager().loginAsync(this.account);
   }
}
