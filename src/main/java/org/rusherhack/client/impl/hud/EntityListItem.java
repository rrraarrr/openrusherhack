package org.rusherhack.client.impl.hud;
import org.rusherhack.client.api.feature.hud.ListHudElement$ListItem;

public abstract class EntityListItem extends ListHudElement$ListItem {
   public abstract double getClosestDistance();

   public EntityListItem(EntityListHud entityListHud) {
      super(entityListHud, entityListHud);
   }
}
