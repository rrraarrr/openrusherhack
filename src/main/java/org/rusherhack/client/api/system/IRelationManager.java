package org.rusherhack.client.api.system;

import java.util.List;
import net.minecraft.world.entity.Entity;
import org.rusherhack.client.api.utils.objects.PlayerRelation;

public interface IRelationManager {
   void addEnemy(String str);

   default boolean isFriend(Entity entity) {
      return this.isFriend(entity.getName().getString());
   }

   boolean isFriend(String str);

   void addFriend(String str);

   void removeFriend(String str);

   default boolean isEnemy(Entity entity) {
      return this.isEnemy(entity.getName().getString());
   }

   boolean isEnemy(String str);

   default void addFriend(Entity entity) {
      this.addFriend(entity.getName().getString());
   }

   List<PlayerRelation> getEnemies();

   default void removeEnemy(Entity entity) {
      this.removeEnemy(entity.getName().getString());
   }

   default void removeFriend(Entity entity) {
      this.removeFriend(entity.getName().getString());
   }

   default void addEnemy(Entity entity) {
      this.addEnemy(entity.getName().getString());
   }

   void removeEnemy(String str);

   List<PlayerRelation> getFriends();
}
