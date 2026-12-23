package org.rusherhack.mixin.mixins.common.client;

import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerSocialManager.class)
public class MixinPlayerSocialManager {
   @Shadow
   @Final
   private Map<String, UUID> discoveredNamesToUUID;

   @Inject(method = "addPlayer", at = @At("TAIL"))
   private void onAddPlayer(PlayerInfo playerInfo, CallbackInfo ci) {
      MixinHelper.onSocialManagerAddPlayer(playerInfo);
   }

   @Inject(method = "removePlayer", at = @At("HEAD"))
   private void onRemovePlayer(UUID uuid, CallbackInfo ci) {
      String str = null;

      for (Entry entry : this.discoveredNamesToUUID.entrySet()) {
         if (((UUID)entry.getValue()).equals(uuid)) {
            str = (String)entry.getKey();
            break;
         }
      }

      MixinHelper.onSocialManagerRemovePlayer(uuid, str);
   }
}
