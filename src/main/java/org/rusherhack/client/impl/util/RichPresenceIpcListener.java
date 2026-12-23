package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.module.client.RichPresence;

import com.google.gson.JsonObject;
import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.IPCListener;
import com.jagrosh.discordipc.entities.Packet;
import com.jagrosh.discordipc.entities.User;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.core.notification.NotificationType;

public final class RichPresenceIpcListener implements IPCListener {
   @Override
   public void onPacketReceived(IPCClient pcClient, Packet packet) {
   }

   @Override
   public void onActivityJoin(IPCClient pcClient, String str) {
   }

   @Override
   public void onPacketSent(IPCClient pcClient, Packet packet) {
   }

   @Override
   public void onDisconnect(IPCClient pcClient, Throwable t) {
      RusherHackClient.rusherHackClient.getNotificationManager().send(NotificationType.ERROR, "Discord Rich Presence disconnected");
   }

   @Override
   public void onReady(IPCClient pcClient) {
      pcClient.sendRichPresence(RichPresence.builder.build());
      RusherHackClient.rusherHackClient.getNotificationManager().send(NotificationType.INFO, "Discord Rich Presence established: " + pcClient.getCurrentUser().getName());
   }

   @Override
   public void onClose(IPCClient pcClient, JsonObject json) {
   }

   @Override
   public void onActivityJoinRequest(IPCClient pcClient, String str, User user) {
   }

   @Override
   public void onActivitySpectate(IPCClient pcClient, String str) {
   }
}
