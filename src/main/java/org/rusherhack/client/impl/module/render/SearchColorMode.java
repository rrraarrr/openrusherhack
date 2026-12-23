package org.rusherhack.client.impl.module.render;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import org.rusherhack.core.utils.ColorUtils;

public enum SearchColorMode {
   DYNAMIC,
   STATIC;

   private static final SearchColorMode[] $VALUES = $values();

   private static SearchColorMode[] $values() {
      SearchColorMode[] searchColorModes = new SearchColorMode[]{DYNAMIC, null};
      searchColorModes[1] = STATIC;
      return searchColorModes;
   }

   public int getItemColor(Item item) {
      return this == DYNAMIC ? ColorUtils.transparency(Search.INSTANCE.searchItemListSetting.getItemColor(item), Search.INSTANCE.colorSetting.getAlpha()) : Search.INSTANCE.colorSetting.getValueRGB();
   }

   static {
   }

   public int getEntityColor(Entity entity) {
      return this == DYNAMIC
         ? ColorUtils.transparency(Search.INSTANCE.searchEntityListSetting.getEntityTypeColor(entity.getType()), Search.INSTANCE.colorSetting.getAlpha())
         : Search.INSTANCE.colorSetting.getValueRGB();
   }

   public int getColor(int n) {
      return this == DYNAMIC ? ColorUtils.transparency(n, Search.INSTANCE.colorSetting.getAlpha()) : Search.INSTANCE.colorSetting.getValueRGB();
   }
}
