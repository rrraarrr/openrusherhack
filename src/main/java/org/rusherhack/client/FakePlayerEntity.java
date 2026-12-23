package org.rusherhack.client;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinAbstractClientPlayer;

public class FakePlayerEntity extends RemotePlayer implements Globals {
   private boolean custom;

   public FakePlayerEntity(@Nullable Player player, String str) {
      super(Globals.mc.level, new GameProfile(UUID.randomUUID(), str));
      if (player != null) {
         if (player.getName().getString().equals(str)) {
            ((IMixinAbstractClientPlayer)this).setPlayerInfo(new PlayerInfo(player.getGameProfile(), false));
         }

         Inventory inventory = player.getInventory();

         for (int i = 0; i < inventory.getContainerSize(); ) {
            Inventory inventory2 = this.getInventory();
            int n = i;
            inventory2.setItem(i++, inventory.getItem(n).copy());
         }

         this.getInventory().setSelectedSlot(inventory.getSelectedSlot());
         this.copyPosition(player);
         this.setYHeadRot(player.yHeadRot);
         this.setShiftKeyDown(player.isShiftKeyDown());
      }
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   public boolean isCustom() {
      return this.custom;
   }

   public FakePlayerEntity(@NotNull Player player) {
      this(player, player.getName().getString());
   }

   public void setCustom(boolean flag) {
      this.custom = flag;
   }
}
