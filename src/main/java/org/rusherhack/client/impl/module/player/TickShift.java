package org.rusherhack.client.impl.module.player;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventTimerSpeed;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class TickShift extends ToggleableModule {
   private final BooleanSetting booleanSetting = new BooleanSetting("2b2t", true);
   private final BooleanSetting autoDisable = new BooleanSetting("AutoDisable", false);
   private float timerSpeed;
   private final NumberSetting<Integer> ticks;
   private final EnumSetting<TickShiftMode> mode = new EnumSetting<>("Mode", TickShiftMode.NORMAL);
   public static TickShift INSTANCE;
   private int chargedTicks;
   public boolean shifting;

   @Subscribe
   private void onTimerSpeed(EventTimerSpeed event) {
      if (this.mode.getValue() == TickShiftMode.TIMER) {
         if (this.timerSpeed != 1.0F) {
            event.setSpeed(this.timerSpeed);
            event.setOverrideTimer(true);
         }
      }
   }

   @Override
   public String getMetadata() {
      return String.valueOf(Math.min(this.chargedTicks, this.ticks.getValue()));
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (!this.shifting) {
         if (this.isMoving()) {
            switch ((TickShiftMode)this.mode.getValue()) {
               case NORMAL:
                  if (this.chargedTicks > 0) {
                     int n = 0;
                     this.shifting = true;

                     for (int i = 0; n < Math.min(this.chargedTicks, this.ticks.getValue()); n = i) {
                        i++;
                        Globals.mc.player.tick();
                     }

                     this.shifting = false;
                     if ((Boolean)this.autoDisable.getValue()) {
                        this.toggle();
                     }
                  }

                  this.chargedTicks = 0;
                  return;
               case TIMER:
                  if (this.chargedTicks > 0) {
                     this.chargedTicks--;
                     if (this.chargedTicks == 0) {
                        if ((Boolean)this.autoDisable.getValue()) {
                           this.toggle();
                        }

                        this.timerSpeed = 1.0F;
                        return;
                     }

                     this.timerSpeed = this.chargedTicks;
                     return;
                  }
                  break;
               default:
                  return;
            }
         } else {
            this.chargedTicks++;
            this.timerSpeed = 1.0F;
         }
      }
   }

   public TickShift() {
      super("TickShift", "Queue up movements while standing still", ModuleCategory.PLAYER);
      Integer n = 20;
      this.ticks = new NumberSetting<>("Ticks", n, 1, 100);
      this.timerSpeed = 1.0F;
      INSTANCE = this;
      this.registerSettings(this.mode, this.ticks, this.autoDisable, this.booleanSetting);
   }

   private boolean isMoving() {
      Vec3 vec;
      if ((vec = Globals.mc.player.getDeltaMovement()).x == 0.0 && !(Math.abs(vec.y) > 0.1) && vec.z == 0.0 && !PlayerUtils.getInput().hasHorizontalInput()) {
         return false;
      }

      return true;
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      if (receive.getPacket() instanceof ClientboundPlayerPositionPacket) {
         this.chargedTicks = 0;
         if ((Boolean)this.autoDisable.getValue()) {
            this.toggle();
         }
      } else if ((Boolean)this.booleanSetting.getValue()) {
         if ((!this.isMoving() || this.chargedTicks > 0) && receive.getPacket() instanceof ClientboundPingPacket) {
            receive.setCancelled(true);
         }
      }
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      if (!(Boolean)this.booleanSetting.getValue()) {
         if (!this.isMoving() && send.getPacket() instanceof ServerboundMovePlayerPacket) {
            send.setCancelled(true);
         }
      }
   }

   @Override
   public void onEnable() {
      this.chargedTicks = 0;
      this.timerSpeed = 1.0F;
   }
}
