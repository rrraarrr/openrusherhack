package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.hud.EntityListItem;
import org.rusherhack.client.impl.hud.EntityListHud;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.StringJoiner;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.ListHudElement$ColorMode;
import org.rusherhack.client.api.system.Colors$ColorMode;
import org.rusherhack.core.utils.MathUtils;

public class EntityListTypeEntry extends EntityListItem {
   private int cachedColor;
   public final List<Entity> entityList;
   private final EntityType<?> entityType;
   public final EntityListHud entityListHud;

   @Override
   public double getClosestDistance() {
      double d = 9999.0;
      Iterator it = this.entityList.iterator();

      while (it.hasNext()) {
         Entity entity = (Entity)it.next();
         if (Globals.mc.player.distanceTo(entity) < d) {
            d = Globals.mc.player.distanceTo(entity);
         }
      }

      return d;
   }

   @Override
   public boolean shouldRemove() {
      return this.entityList.isEmpty();
   }

   public EntityListTypeEntry(EntityListHud entityListHud2, EntityType entityType2) {
      super(entityListHud2);
      this.entityListHud = entityListHud2;
      this.entityList = new ArrayList<>();
      this.cachedColor = -1;
      this.entityType = entityType2;
   }

   @Override
   public int getColor(int n) {
      if (EntityListHud.getColorMode(this.entityListHud).getValue() == ListHudElement$ColorMode.DYNAMIC && !EntityListHud.getColorSetting(this.entityListHud).isRainbow()) {
         if (!this.entityList.isEmpty()) {
            return this.cachedColor = RusherHackAPI.colors().getEntityColor(this.entityList.get(0), Colors$ColorMode.STATIC).getRGB();
         }

         if (this.cachedColor != -1) {
            return this.cachedColor;
         }
      }

      return super.getColor(n);
   }

   @Override
   public void tick() {
      super.tick();
      this.entityList.removeIf(a -> {
         if (!this.entityListHud.entitySet.contains(a)) {
            return true;
         } else {
            return false;
         }
      });
   }

   @Override
   public Component getText() {
      MutableComponent component = this.entityType.getDescription().copy();
      if ((Boolean)this.entityListHud.metadata.getValue()) {
         StringJoiner joiner = new StringJoiner(", ");
         if ((Boolean)this.entityListHud.count.getValue()) {
            joiner.add("x" + this.entityList.size());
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
}
