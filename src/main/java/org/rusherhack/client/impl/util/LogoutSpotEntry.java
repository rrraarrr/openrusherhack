package org.rusherhack.client.impl.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public record LogoutSpotEntry(GameProfile profile, Vec3 vec, Player player, long time) {

   public long getTime() {
      return this.time;
   }

   public Vec3 getVec() {
      return this.vec;
   }

   public Player getPlayer() {
      return this.player;
   }

   public GameProfile getProfile() {
      return this.profile;
   }
}
