package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.util.switchmap.ServerStateSwitchMap;
import org.rusherhack.client.impl.hud.PingHud;

import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.packet.IMixinClientPacketListener;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.network.EventPlayerConnection;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.system.IServerState;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.Setting;

public final class ServerState implements IServerState, Globals {
   private int playerSlot;
   private List<PlayerInfo> playerInfoList;
   private float playerYaw;
   private final LinkedList<Double> doubleList;
   private long lastUpdate;
   private final int TPS_SAMPLE_WINDOW;
   private double playerX;
   private float tps;
   private boolean playerSprinting;
   private boolean playerListDirty;
   private Input input;
   public static final ServerState serverState = new ServerState();
   private double playerZ;
   private double playerY;
   private float playerPitch;
   private long lastTimePacketMs;
   private static final long g = -1L;

   @Override
   public float getPing() {
      return PingHud.getPing();
   }

   private ServerState() {
      super();
      long l = g;
      long l2 = g;

      this.playerInfoList = new ArrayList<>();
      this.playerListDirty = false;
      this.TPS_SAMPLE_WINDOW = 20;
      this.lastTimePacketMs = l2;
      this.lastUpdate = l;
      this.doubleList = new LinkedList<>();
      this.tps = 20.0F;
   }

   @Override
   public String getServerIP() {
      return Globals.mc.getCurrentServer() != null ? Globals.mc.getCurrentServer().ip : "localhost";
   }

   @Subscribe(stage = Stage.POST)
   private void onPacketReceive(EventPacket$Receive receive) {
      if (receive.getPacket() instanceof ClientboundPlayerInfoUpdatePacket || receive.getPacket() instanceof ClientboundPlayerInfoRemovePacket) {
         this.playerListDirty = true;
      }
   }

   @Override
   public long getLastUpdate() {
      return this.lastUpdate;
   }

   @Subscribe
   private void onPacketReceive2(EventPacket$Receive receive) {
      long l = System.currentTimeMillis();
      if (!(receive.getPacket() instanceof ClientboundPlayerChatPacket) && !(receive.getPacket() instanceof ClientboundSystemChatPacket)) {
         this.lastUpdate = l;
      }

      if (receive.getPacket() instanceof ClientboundSetTimePacket && Globals.mc.level != null) {
         if (this.doubleList.size() < 5) {
            this.doubleList.add(20.0);
            this.lastTimePacketMs = l;
         } else {
            long l2 = l - this.lastTimePacketMs;
            this.lastTimePacketMs = l;
            double d = 1000.0 / l2 * 20.0;
            this.doubleList.add(d);
            if (this.doubleList.size() > 60) {
               this.doubleList.removeFirst();
            }

            double d2 = 0.0;
            Iterator it = this.doubleList.descendingIterator();
            int n = 0;

            for (Iterator it2 = it; it2.hasNext(); it2 = it) {
               Objects.requireNonNull(this);
               if (n >= 20) {
                  break;
               }

               Double d3 = (Double)it.next();
               n++;
               d2 += d3;
            }

            this.tps = (float)(d2 / n);
         }
      }
   }

   @Subscribe
   private void onPlayerConnection(EventPlayerConnection event) {
      this.playerListDirty = true;
   }

   @Override
   public double getPlayerX() {
      return this.playerX;
   }

   @Override
   public float getTPS(boolean flag) {
      return flag ? Math.min(this.tps, 20.0F) : this.tps;
   }

   @Override
   public boolean isPlayerSprinting() {
      return this.playerSprinting;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.playerListDirty) {
         try {
            ImmutableMap immutableMap = ImmutableMap.copyOf(((IMixinClientPacketListener)Globals.mc.player.connection).getPlayerInfoMap());
            this.playerInfoList = new CopyOnWriteArrayList<>(immutableMap.values());
            return;
         } catch (Throwable e) {
         }
      }
   }

   @Override
   public double getPlayerY() {
      return this.playerY;
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      this.playerListDirty = true;
   }

   @Override
   public double getPlayerZ() {
      return this.playerZ;
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.doubleList.clear();
      this.lastTimePacketMs = System.currentTimeMillis();
      this.playerListDirty = true;
   }

   public ItemStack getItemInHand(InteractionHand hand) {
      switch (ServerStateSwitchMap.ints2[hand.ordinal()]) {
         case 1:
            return Globals.mc.player.getInventory().getItem(this.getPlayerSlot());
         case 2:
            return Globals.mc.player.getOffhandItem();
         default:
            throw new MatchException(null, null);
      }
   }

   @Subscribe(stage = Stage.POST, priority = -1337)
   private void onPacketSend(EventPacket$Send send) {
      if (!send.isCancelled() && Globals.mc.player != null) {
         Packet packet;
         if ((packet = send.getPacket()) instanceof ServerboundPlayerInputPacket) {
            ServerboundPlayerInputPacket packet2 = (ServerboundPlayerInputPacket)packet;
            this.input = packet2.input();
         } else {
            Packet packet3;
            if ((packet3 = send.getPacket()) instanceof ServerboundPlayerCommandPacket) {
               ServerboundPlayerCommandPacket packet4 = (ServerboundPlayerCommandPacket)packet3;
               switch (ServerStateSwitchMap.ints[packet4.getAction().ordinal()]) {
                  case 1:
                     this.playerSprinting = true;
                     return;
                  case 2:
                     this.playerSprinting = false;
               }
            } else {
               Packet packet5;
               if ((packet5 = send.getPacket()) instanceof ServerboundMovePlayerPacket) {
                  ServerboundMovePlayerPacket packet6;
                  if ((packet6 = (ServerboundMovePlayerPacket)packet5).hasPosition()) {
                     this.playerX = packet6.getX(Globals.mc.player.getX());
                     this.playerY = packet6.getY(Globals.mc.player.getY());
                     this.playerZ = packet6.getZ(Globals.mc.player.getZ());
                  }

                  if (packet6.hasRotation()) {
                     this.playerYaw = packet6.getYRot(Globals.mc.player.getYRot());
                     this.playerPitch = packet6.getXRot(Globals.mc.player.getXRot());
                     return;
                  }
               } else {
                  Packet packet7;
                  if ((packet7 = send.getPacket()) instanceof ServerboundSetCarriedItemPacket) {
                     ServerboundSetCarriedItemPacket packet8 = (ServerboundSetCarriedItemPacket)packet7;
                     this.playerSlot = packet8.getSlot();
                  }
               }
            }
         }
      }
   }

   @Override
   public float getPlayerYaw() {
      return this.playerYaw;
   }

   @Override
   public float getPlayerPitch() {
      return this.playerPitch;
   }

   @Override
   public boolean isPlayerSneaking() {
      return this.getInput().shift();
   }

   @Override
   public Collection<PlayerInfo> getOnlinePlayers() {
      return this.playerInfoList;
   }

   @Override
   public Input getInput() {
      if (this.input == null) {
         this.input = Globals.mc.player.input.keyPresses;
      }

      return this.input;
   }

   @Override
   public int getPlayerSlot() {
      return this.playerSlot;
   }
}
