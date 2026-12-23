package org.rusherhack.client.impl.gui.screen;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.gui.IMixinDisconnectedScreen;

public final class AutoReconnectScreen extends DisconnectedScreen {
   private boolean reauthenticated = false;
   private final Future<Boolean> future;

   @Override
   public void tick() {
      super.tick();
      if (this.future.isDone()) {
         try {
            if (this.future.get()) {
               this.reauthenticated = true;
            }
         } catch (InterruptedException | ExecutionException e) {
         }

         Screen screen = ((IMixinDisconnectedScreen)(Object)this).getParent();
         MutableComponent component;
         if (this.reauthenticated) {
            component = Component.literal("[rusherhack] Successfully re-authenticated. Please try joining the server again.");
         } else {
            component = Component.literal("[rusherhack] Failed to automatically re-authenticate you. Please try restarting the game.");
         }

         Globals.mc.setScreen(new DisconnectedScreen(screen, this.title, component));
      }
   }

   public Future<Boolean> getAuthFuture() {
      return this.future;
   }

   public boolean isReauthenticated() {
      return this.reauthenticated;
   }

   public AutoReconnectScreen(Screen screen, Future<Boolean> future2) {
      super(screen, CommonComponents.CONNECT_FAILED, Component.literal("[rusherhack] Session failed, attempting to automatically re-authenticate you."));
      this.future = future2;
   }
}
