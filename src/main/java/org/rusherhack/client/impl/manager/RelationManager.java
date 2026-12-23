package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.config.RelationListConfig;
import org.rusherhack.client.impl.gui.window.RelationsWindow;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.system.IRelationManager;
import org.rusherhack.client.api.utils.objects.PlayerRelation;
import org.rusherhack.client.api.utils.objects.PlayerRelation$State;

public final class RelationManager implements IRelationManager {
   private final RelationListConfig relationListConfig = new RelationListConfig();

   @Override
   public List<PlayerRelation> getFriends() {
      ArrayList list = new ArrayList();
      Iterator it = this.relationListConfig.getItems().iterator();

      while (it.hasNext()) {
         PlayerRelation playerRelation;
         if ((playerRelation = (PlayerRelation)it.next()).state() == PlayerRelation$State.FRIEND) {
            list.add(playerRelation);
         }
      }

      return list;
   }

   @Override
   public void removeFriend(String str) {
      this.relationListConfig.getItems().removeIf(a -> {
         PlayerRelation playerRelation = a;
         return playerRelation.username().equalsIgnoreCase(str);
      });
      RelationsWindow.INSTANCE.refreshLists();
   }

   @Override
   public void removeEnemy(String str) {
      this.relationListConfig.getItems().removeIf(a -> {
         PlayerRelation playerRelation = a;
         return playerRelation.username().equalsIgnoreCase(str);
      });
      RelationsWindow.INSTANCE.refreshLists();
   }

   public void addEnemyWithAlias(String str, String str2) {
      this.removeFriend(str);
      this.relationListConfig.getItems().add(new PlayerRelation(str, str2, PlayerRelation$State.ENEMY));
      RelationsWindow.INSTANCE.refreshLists();
   }

   @Override
   public List<PlayerRelation> getEnemies() {
      ArrayList list = new ArrayList();
      Iterator it = this.relationListConfig.getItems().iterator();

      while (it.hasNext()) {
         PlayerRelation playerRelation;
         if ((playerRelation = (PlayerRelation)it.next()).state() == PlayerRelation$State.ENEMY) {
            list.add(playerRelation);
         }
      }

      return list;
   }

   @Override
   public boolean isEnemy(String str) {
      Iterator it = this.relationListConfig.getItems().iterator();

      while (it.hasNext()) {
         PlayerRelation playerRelation;
         if ((playerRelation = (PlayerRelation)it.next()).username().equalsIgnoreCase(str)) {
            if (playerRelation.state() == PlayerRelation$State.ENEMY) {
               return true;
            }

            return false;
         }
      }

      return false;
   }

   public void addFriendWithAlias(String str, String str2) {
      this.removeEnemy(str);
      this.relationListConfig.getItems().add(new PlayerRelation(str, str2, PlayerRelation$State.FRIEND));
      RelationsWindow.INSTANCE.refreshLists();
   }

   public void clearByState(PlayerRelation$State state) {
      this.relationListConfig.getItems().removeIf(a -> {
         PlayerRelation playerRelation = a;
         if (playerRelation.state() == state) {
            return true;
         } else {
            return false;
         }
      });
      RelationsWindow.INSTANCE.refreshLists();
   }

   @Override
   public void addFriend(String str) {
      this.addFriendWithAlias(str, str);
   }

   @Override
   public void addEnemy(String str) {
      this.addEnemyWithAlias(str, str);
   }

   public RelationManager() {
      RusherHackClient.rusherHackClient.getConfigManager().registerConfig(this.relationListConfig, this.relationListConfig);
   }

   @Override
   public boolean isFriend(String str) {
      Iterator it = this.relationListConfig.getItems().iterator();

      while (it.hasNext()) {
         PlayerRelation playerRelation;
         if ((playerRelation = (PlayerRelation)it.next()).username().equalsIgnoreCase(str)) {
            if (playerRelation.state() == PlayerRelation$State.FRIEND) {
               return true;
            }

            return false;
         }
      }

      return false;
   }
}
