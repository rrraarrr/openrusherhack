package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.hud.EntityListItem;
import org.rusherhack.client.impl.hud.EntityListHud;

import java.util.StringJoiner;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.rusherhack.client.NametagUtils;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.ListHudElement$ColorMode;
import org.rusherhack.client.api.system.Colors$ColorMode;
import org.rusherhack.core.utils.MathUtils;

public final class EntityListEntityEntry extends EntityListItem {
   private final Entity entity;
   public final EntityListHud entityListHud;

   public EntityListEntityEntry(EntityListHud entityListHud2, Entity entity2) {
      super(entityListHud2);
      this.entityListHud = entityListHud2;
      this.entity = entity2;
   }

   @Override
   public int getColor(int n) {
      return EntityListHud.getColorModeAlt(this.entityListHud).getValue() == ListHudElement$ColorMode.DYNAMIC && !EntityListHud.getColorSettingAlt(this.entityListHud).isRainbow()
         ? RusherHackAPI.colors().getEntityColor(this.entity, Colors$ColorMode.STATIC).getRGB()
         : super.getColor(n);
   }

   @Override
   public boolean shouldRemove() {
      if (!this.entityListHud.entitySet.contains(this.entity)) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public double getClosestDistance() {
      return Globals.mc.player.distanceTo(this.entity);
   }

   @Override
   public Component getText() {
      MutableComponent component = Component.literal(this.entity.getName().getString());
      if ((Boolean)this.entityListHud.metadata.getValue()) {
         StringJoiner joiner = new StringJoiner(", ");
         if ((Boolean)this.entityListHud.count.getValue()) {
            Entity entity2 = this.entity;
            if (this.entity instanceof ItemEntity) {
               ItemEntity itemEntity = (ItemEntity)entity2;
               joiner.add("x" + itemEntity.getItem().getCount());
            }
         }

         if ((Boolean)this.entityListHud.health.getValue()) {
            Entity entity3 = this.entity;
            if (this.entity instanceof LivingEntity) {
               LivingEntity living = (LivingEntity)entity3;
               joiner.add(MathUtils.round(living.getHealth(), 0) + "HP");
            }
         }

         if ((Boolean)this.entityListHud.distance.getValue()) {
            double d = this.entity.distanceTo(Globals.mc.player);
            joiner.add(MathUtils.round(d, 1) + "m");
         }

         Entity entity4 = this.entity;
         if (this.entity instanceof Player) {
            Player player = (Player)entity4;
            if ((Boolean)this.entityListHud.ping.getValue()) {
               PlayerInfo playerInfo;
               int n = (playerInfo = Globals.mc.player.connection.getPlayerInfo(this.entity.getUUID())) != null ? playerInfo.getLatency() : -1;
               joiner.add(n + "ms");
            }

            int n2;
            if ((Boolean)this.entityListHud.pops.getValue() && (n2 = NametagUtils.nametagUtils.getTotemPops(player)) > 0) {
               joiner.add(n2 + "pops");
            }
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
