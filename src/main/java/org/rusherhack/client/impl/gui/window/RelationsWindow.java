package org.rusherhack.client.impl.gui.window;
import org.rusherhack.client.impl.gui.list.RelationItemContent;
import org.rusherhack.client.impl.gui.list.RelationsListView;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.events.internal.EventRusherHack$PostInit;
import org.rusherhack.client.api.feature.window.ResizeableWindow;
import org.rusherhack.client.api.render.graphic.VectorGraphic;
import org.rusherhack.client.api.ui.window.view.TabbedView;
import org.rusherhack.client.api.ui.window.view.WindowView;
import org.rusherhack.client.api.utils.objects.PlayerRelation;
import org.rusherhack.core.event.subscribe.Subscribe;

public final class RelationsWindow extends ResizeableWindow {
   private final RelationsListView friendsListView;
   private final List<RelationItemContent> relationItemContentList;
   private final RelationsListView enemiesListView;
   private final TabbedView tabbedView;
   public final List<RelationItemContent> relationItemContentList2 = new ArrayList<>();
   public static RelationsWindow INSTANCE;

   public RelationsWindow() {
      super("Relations", 300.0, 310.0, 150.0, 100.0);
      this.relationItemContentList = new ArrayList<>();
      INSTANCE = this;

      RelationsWindow relationsWindow;
      label13: {
         try {
            this.setIcon(new VectorGraphic("rusherhack/graphics/windows/relations_window.svg", 64, 64));
         } catch (Exception e) {
            RusherHackClient.logger.error("Failed to load icon for Relations window", new Object[]{e});
            relationsWindow = this;
            break label13;
         }

         relationsWindow = this;
      }

      relationsWindow.setMinWidth(100.0);
      this.setMinHeight(100.0);
      this.friendsListView = new RelationsListView(this, "Friends", this, this.relationItemContentList2);
      this.enemiesListView = new RelationsListView(this, "Enemies", this, this.relationItemContentList);
      this.tabbedView = new TabbedView(this, List.of(this.friendsListView, this.enemiesListView));
      RusherHackClient.eventBus.subscribe(this);
   }

   @Override
   public WindowView getRootView() {
      return this.tabbedView;
   }

   @Subscribe
   private void onRusherHackPostInit(EventRusherHack$PostInit postInit) {
      this.refreshLists();
   }

   public void refreshLists() {
      this.relationItemContentList2.clear();
      Iterator it;
      Iterator it2 = it = RusherHackClient.rusherHackClient.getRelationManager().getFriends().iterator();

      while (it2.hasNext()) {
         PlayerRelation playerRelation = (PlayerRelation)it.next();
         it2 = it;
         this.relationItemContentList2.add(new RelationItemContent(this, playerRelation, this.friendsListView));
      }

      this.friendsListView.resort();
      this.relationItemContentList.clear();
      Iterator it3;
      it2 = it3 = RusherHackClient.rusherHackClient.getRelationManager().getEnemies().iterator();

      while (it2.hasNext()) {
         PlayerRelation playerRelation2 = (PlayerRelation)it3.next();
         it2 = it3;
         this.relationItemContentList.add(new RelationItemContent(this, playerRelation2, this.enemiesListView));
      }

      this.enemiesListView.resort();
   }
}
