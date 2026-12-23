package org.rusherhack.client.impl.gui.component;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.module.combat.AutoDisconnect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;

public final class AutoDisconnectTriggerGroup extends CollapsibleSettingGroup {
   public final AutoDisconnect autoDisconnect;

   public AutoDisconnectTriggerGroup(AutoDisconnect autoDisconnect2, String str, String str2) {
      super(str, str2);
      this.autoDisconnect = autoDisconnect2;
   }

   @Override
   public boolean matches(Entity entity) {
      if (entity instanceof MinecartTNT && (Boolean)this.autoDisconnect.tNTMinecarts.getValue()) {
         return true;
      } else if (entity instanceof Warden && (Boolean)this.autoDisconnect.wardens.getValue()) {
         return true;
      } else if (entity instanceof Player player
         && !Globals.mc.player.equals(player)
         && (Boolean)this.autoDisconnect.enemies.getValue()
         && RusherHackAPI.getRelationManager().isEnemy(player.getName().getString())) {
         return true;
      } else {
         boolean flag;
         return (flag = super.matches(entity)) && !(entity instanceof Player) && entity.getVehicle() != null ? false : flag;
      }
   }
}
