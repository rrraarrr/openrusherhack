package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.util.CachedTexture;
import org.rusherhack.client.impl.module.client.Capes;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.rusherhack.client.CryptoUtils;
import org.rusherhack.client.TextureResource;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.internal.EventRusherHack$PostInit;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.utils.WebUtils;
import org.rusherhack.client.impl.events.game.EventPlayerSkin;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.utils.Timer;

public final class ResourceCacheManager {
   private Capes capes;
   private final HashMap<Integer, TextureResource> hashMap = new HashMap<>();
   private final HashMap<PlayerInfo, PlayerSkin> playerInfoMap = new HashMap<>();
   private final HashMap<UUID, Integer> uUIDMap = new HashMap<>();
   private final Timer timer = new Timer();
   private static final long e = 10L;

   public ResourceCacheManager() {
      this.capes = null;
      RusherHackClient.eventBus.subscribe(this);
      this.refreshCapesAsync();
   }

   @Subscribe
   private void onPlayerSkin(EventPlayerSkin event) {
      if (!this.capes.isToggled()) {
         return;
      }
      PlayerInfo playerInfo = event.getPlayerInfo();
      PlayerSkin playerSkin = event.getPlayerSkin();
      PlayerSkin playerSkin2;
      if (this.playerInfoMap.containsKey(playerInfo) && (playerSkin2 = this.playerInfoMap.get(playerInfo)).body().equals(playerSkin.body())) {
         event.setPlayerSkin(playerSkin2);
         return;
      }
      Identifier id = this.getCapeTexture(playerInfo.getProfile().id());
      if (id != null) {
         PlayerSkin playerSkin3 = new PlayerSkin(playerSkin.body(), new CachedTexture(this, id), playerSkin.elytra(), playerSkin.model(), playerSkin.secure());
         this.playerInfoMap.put(playerInfo, playerSkin3);
         event.setPlayerSkin(playerSkin3);
      }
   }

   @Subscribe
   private void onRusherHackPostInit(EventRusherHack$PostInit postInit) {
      this.capes = RusherHackClient.rusherHackClient.getModuleManager().getModule(Capes.class);
   }

   private static void lambda$getCapeTexture$1(int n, TextureResource textureResource) {
      try {
         URI uri = URI.create("https://newauth.rusherhack.net/api/capes/" + n);
         try (InputStream inputStream = WebUtils.sendCheckedGetRequest(uri, HttpResponse.BodyHandlers.ofInputStream()).body()) {
            NativeImage image = NativeImage.read(inputStream);
            RusherHackAPI.schedule(() -> textureResource.uploadImage(image));
         }
      } catch (Throwable e2) {
         RusherHackClient.logger.warn("Failed to download cape textures: {0}", new Object[]{e2.getMessage(), e2});
      }
   }

   public void refreshCapesAsync() {
      CryptoUtils.executorService2.submit(() -> {});
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      if (this.capes.isToggled() && this.timer.passed(TimeUnit.MINUTES.toMillis(e))) {
         this.refreshCapesAsync();
         this.timer.reset();
      }
   }

   public Identifier getCapeTexture(UUID uuid) {
      if (!this.uUIDMap.containsKey(uuid)) {
         return null;
      }
      int n = this.uUIDMap.get(uuid);
      if (!this.hashMap.containsKey(n)) {
         TextureResource textureResource = new TextureResource();
         this.hashMap.put(n, textureResource);
         CryptoUtils.executorService2.execute(() -> lambda$getCapeTexture$1(n, textureResource));
      }
      TextureResource textureResource2 = this.hashMap.get(n);
      return textureResource2 == null ? null : textureResource2.getIdentifier();
   }

}
