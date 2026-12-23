package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.hud.EntityListHud;

import java.util.Iterator;
import java.util.StringJoiner;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import org.rusherhack.core.utils.MathUtils;

public final class EntityListItemEntry extends EntityListTypeEntry {
   private int totalCount;
   public final EntityListHud entityListHud;
   private final Item item;

   public EntityListItemEntry(EntityListHud entityListHud2, Item item2) {
      super(entityListHud2, EntityType.ITEM);
      this.entityListHud = entityListHud2;
      this.item = item2;
   }

   @Override
   public Component getText() {
      MutableComponent component = this.item.getName().copy();
      if ((Boolean)this.entityListHud.metadata.getValue()) {
         StringJoiner joiner = new StringJoiner(", ");
         if ((Boolean)this.entityListHud.count.getValue()) {
            joiner.add("x" + this.totalCount);
         }

         if ((Boolean)this.entityListHud.distance.getValue()) {
            double d = this.getClosestDistance();
            joiner.add(MathUtils.round(d, 1) + "m");
         }

         if (joiner.length() > 0) {
            Style style = Style.EMPTY.withColor(ChatFormatting.GRAY);
            Style style2 = Style.EMPTY.withColor(this.entityListHud.colorSetting.getValueRGB());
            MutableComponent component2;
            (component2 = Component.literal(" ")).append(Component.literal("[").withStyle(style));
            component2.append(Component.literal(String.valueOf(joiner)).withStyle(style2));
            component2.append(Component.literal("]").withStyle(style));
            component.append(component2);
         }
      }

      return component;
   }

   @Override
   public void tick() {
      super.tick();
      this.totalCount = 0;
      Iterator it = this.entityList.iterator();

      while (it.hasNext()) {
         ItemEntity itemEntity = (ItemEntity)((Entity)it.next());
         this.totalCount = this.totalCount + itemEntity.getItem().getCount();
      }
   }
}
