package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.module.misc.PingSpoof;

import java.util.ArrayDeque;
import java.util.Queue;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.rusherhack.client.FakePlayerEntity;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.impl.events.game.EventPlayerDeath;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class Blink extends ToggleableModule {
   public static Blink INSTANCE;
   private final Timer timer = new Timer();
   private final Queue<Packet<?>> packetQueue;
   public RemotePlayer remotePlayer;
   private final NumberSetting<Float> timeLimit = new NumberSetting<>("TimeLimit", "Seconds after enabling in which blink will be disabled", 0.0F, 0.0F, 15.0F);

   @Override
   public void onDisable() {
   }

   @Subscribe
   private void onPlayerDeath(EventPlayerDeath event) {
      this.toggle();
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      this.toggle();
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.timeLimit.getValue() != 0.0F && this.timer.passed(this.timeLimit.getValue() * 1000.0F)) {
         this.toggle();
      }
   }

   @Override
   public void onEnable() {
      if (Globals.mc.level != null && !Globals.mc.isLocalServer()) {
         this.remotePlayer = new FakePlayerEntity(Globals.mc.player);
         this.remotePlayer.setId(-1234);
         Globals.mc.level.addEntity(this.remotePlayer);
         this.timer.reset();
      } else {
         this.toggle();
      }
   }

   public Blink() {
      super("Blink", "Holds your packets until you disable it", ModuleCategory.PLAYER);
      this.packetQueue = new ArrayDeque<>();
      INSTANCE = this;
      this.registerSettings(new Setting[]{this.timeLimit});
   }

   @Override
   public String getMetadata() {
      return this.timeLimit.getValue() != 0.0F ? (long)(this.timeLimit.getValue() * 1000.0F - (float)this.timer.getTime()) + "ms" : this.timer.getTime() + "ms";
   }

   @Subscribe(priority = -1002, ignoreCancelled = true)
   private void onPacketSend(EventPacket$Send send) {
      if (Globals.mc.player.isAlive() && PingSpoof.INSTANCE.packetTypeList.contains(send.getPacket().type())) {
         this.packetQueue.add(send.getPacket());
         send.setCancelled(true);
      }
   }

   @Override
   public void setToggled(boolean flag) {
      Blink blink;
      label31: {
         if (this.isToggled() && !flag) {
            if (Globals.mc.level == null || Globals.mc.isLocalServer()) {
               blink = this;
               this.packetQueue.clear();
               break label31;
            }

            for (Blink blink2 = this; !blink2.packetQueue.isEmpty(); blink2 = this) {
               PingSpoof.sendPacketImmediate(this.packetQueue.poll());
            }

            if (this.remotePlayer != null) {
               Globals.mc.level.removeEntity(this.remotePlayer.getId(), RemovalReason.DISCARDED);
               this.remotePlayer = null;
            }
         }

         blink = this;
      }

      super.setToggled(flag);
   }
}
