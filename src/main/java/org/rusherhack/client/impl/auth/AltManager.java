package org.rusherhack.client.impl.auth;
import org.rusherhack.client.impl.config.AltListConfig;
import org.rusherhack.client.impl.gui.window.AltManagerWindow;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import net.minecraft.client.User;
import org.rusherhack.client.RusherHackClient;

public final class AltManager {
   private final AltListConfig altListConfig = new AltListConfig();
   public static final boolean DEBUG = System.getProperty("rusherhack.debug.altmanager", "false").equalsIgnoreCase("true");
   private final ExecutorService executorService = Executors.newSingleThreadExecutor();

   private User login(AltAccount altAccount) {
      String str = altAccount.username;
      if (altAccount.password.isEmpty()) {
         RusherHackClient.logger.info("Logged in with offline account: " + str);
         return new User(str, UUID.nameUUIDFromBytes(str.getBytes()), "", Optional.empty(), Optional.empty());
      } else {
         MicrosoftAuthFlow microsoftAuthFlow;
         MicrosoftAuthFlow microsoftAuthFlow2 = microsoftAuthFlow = new MicrosoftAuthFlow();
         microsoftAuthFlow2.loadAccount(altAccount);
         try {
            microsoftAuthFlow2.login();
         } catch (com.mojang.authlib.exceptions.AuthenticationException e) {
            throw new RuntimeException(e);
         }
         RusherHackClient.logger.info("Logged in with Microsoft: " + microsoftAuthFlow.getGameProfile().name());
         return new User(microsoftAuthFlow.getGameProfile().name(), microsoftAuthFlow.getGameProfile().id(), microsoftAuthFlow.getL(), Optional.empty(), Optional.empty());
      }
   }

   public boolean addAlt(AltAccount altAccount) {
      return false;
   }

   public List<AltAccount> getAlts() {
      return this.altListConfig.getItems();
   }

   public void removeAlt(AltAccount altAccount) {
      this.altListConfig.getItems().remove(altAccount);
      AltManagerWindow.INSTANCE.markDirty();
   }

   public void refreshAlt(AltAccount altAccount) {
      this.altListConfig.appendItem(altAccount);
      AltManagerWindow.INSTANCE.markDirty();
   }

   public Future<Boolean> loginAsync(AltAccount altAccount) {
      return this.executorService.submit(() -> this.addAlt(altAccount));
   }

   public AltManager() {
      RusherHackClient.rusherHackClient.getConfigManager().registerConfig(this.altListConfig, this.altListConfig);
   }
}
