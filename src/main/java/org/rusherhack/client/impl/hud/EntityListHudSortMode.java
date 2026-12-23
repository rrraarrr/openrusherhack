package org.rusherhack.client.impl.hud;
import java.util.Comparator;
import org.rusherhack.client.api.feature.hud.ListHudElement$ListItem;

public enum EntityListHudSortMode {
   LEXICOGRAPHICAL(Comparator.comparingDouble(a -> -a.getWidth())),
   ALPHABETICAL(Comparator.comparing(ListHudElement$ListItem::toString)),
   DISTANCE_CLOSEST(Comparator.comparingDouble(EntityListItem::getClosestDistance)),
   DISTANCE_FURTHEST(Comparator.comparingDouble(a2 -> -a2.getClosestDistance())),
   NONE(null);

   private static final EntityListHudSortMode[] $VALUES = $values();
   public final Comparator<EntityListItem> comparator;

   private static EntityListHudSortMode[] $values() {
      EntityListHudSortMode[] entityListHudSortModes = new EntityListHudSortMode[]{LEXICOGRAPHICAL, null, null, null, null};
      entityListHudSortModes[1] = ALPHABETICAL;
      entityListHudSortModes[2] = DISTANCE_CLOSEST;
      entityListHudSortModes[3] = DISTANCE_FURTHEST;
      entityListHudSortModes[4] = NONE;
      return entityListHudSortModes;
   }

   EntityListHudSortMode(Comparator<EntityListItem> comparator2) {
      this.comparator = comparator2;
   }

   static {
   }
}
