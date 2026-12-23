package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.impl.baritone.BaritonePathHelper;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.entity.player.Abilities;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class Flight extends ToggleableModule {
   private final NumberSetting<Double> speed = new NumberSetting<>("Speed", 1.0, 0.0, 2.0).incremental(0.05);
   private final NumberSetting<Float> verticalSpeed = new NumberSetting<>("VerticalSpeed", 1.0F, 0.1F, 10.0F).setVisibility(() -> this.mode.getValue() == FlightMode.NORMAL);
   private final BooleanSetting acceleration = new BooleanSetting("Acceleration", false);
   private int antiKickTicks;
   private final NumberSetting<Double> maxSpeed = new NumberSetting<>("MaxSpeed", 2.0, 1.0, 10.0).incremental(0.1);
   private final NumberSetting<Float> speed2 = new NumberSetting<>("Speed", 1.0F, 0.1F, 10.0F).incremental(0.1);
   private final BooleanSetting booleanSetting;
   private final BooleanSetting antiKick = new BooleanSetting("AntiKick", true);
   private double currentSpeed;
   private int pauseTicks;
   private final EnumSetting<FlightMode> mode = new EnumSetting<>("Mode", FlightMode.NORMAL);

   public Flight() {
      super("Flight", "Fly like a bird", ModuleCategory.MOVEMENT);
      BooleanSetting setting = new BooleanSetting("BobFix", true);
      this.booleanSetting = setting.setHidden(true);
      this.currentSpeed = 0.0;
      this.pauseTicks = 0;
      this.acceleration.addSubSettings(this.speed, this.maxSpeed);
      this.antiKick.addSubSettings(new Setting[]{this.booleanSetting});
      this.registerSettings(this.mode, this.speed2, this.verticalSpeed, this.antiKick, this.acceleration);
   }

   private double getAntiKickY() {
      if ((Boolean)this.booleanSetting.getValue() && !PlayerUtils.getInput().hasHorizontalInput()) {
         switch (this.antiKickTicks) {
            case 0:
               return -0.04;
            case 1:
               return 0.04;
            default:
               return 0.0;
         }
      } else {
         return Globals.mc.player.tickCount % 2 == 0 ? 0.04 : -0.04;
      }
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   @Subscribe
   private void onMove(EventMove event) {
      if (!BaritonePathHelper.baritoneController.isPathing() && this.pauseTicks <= 0) {
         PlayerInput text = PlayerUtils.getInput();
         double d = this.updateSpeed(this.speed2.getValue().floatValue());
         Flight flight;
         switch ((FlightMode)this.mode.getValue()) {
            case NORMAL:
               boolean flag = false;
               int n = 0;
               if (text.jumping()) {
                  n++;
               }

               if (text.sneaking()) {
                  n--;
               }

               if (n != 0 || !(Boolean)this.antiKick.getValue()) {
                  event.setY(n * this.verticalSpeed.getValue());
               }

               double[] doubles = PlayerUtils.getDirectionalSpeed(d);
               flight = this;
               event.setX(doubles[0]);
               event.setZ(doubles[1]);
               break;
            case CREATIVE:
               Abilities abilities;
               Abilities abilities2 = abilities = Globals.mc.player.getAbilities();
               abilities2.mayfly = abilities2.flying = true;
               abilities.setFlyingSpeed((float)(0.05F * d));
            default:
               flight = this;
         }

         if ((Boolean)flight.antiKick.getValue()
            && !Globals.mc.player.onGround()
            && Globals.mc.player.tickCount % 20 == 0
            && event.getY() > Math.max(0.0, this.getAntiKickY())) {
            event.setY(-0.04);
         }
      }
   }

   @Subscribe(stage = Stage.POST, priority = -100)
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundSetEntityMotionPacket
         && ((ClientboundSetEntityMotionPacket)packet).getId() == Globals.mc.player.getId()
         && !receive.isCancelled()) {
         this.currentSpeed = 0.0;
         this.pauseTicks = 4;
      }
   }

   private double updateSpeed(double d) {
      double d2 = d;
      if ((Boolean)this.acceleration.getValue()) {
         if (this.currentSpeed > d) {
            d = this.currentSpeed;
         }

         if (PlayerUtils.getInput().hasHorizontalInput()) {
            double d3;
            if ((d3 = d + this.speed.getValue() / 20.0) > this.maxSpeed.getValue()) {
               d3 = this.maxSpeed.getValue();
            }

            this.currentSpeed = d3;
            return d3;
         } else {
            this.currentSpeed = d2;
            return d2;
         }
      } else {
         this.currentSpeed = d2;
         return d;
      }
   }

   @Override
   public void onDisable() {
      if (Globals.mc.player != null) {
         this.pauseTicks = 0;
         this.currentSpeed = this.speed2.getValue().floatValue();
         Abilities abilities = Globals.mc.player.getAbilities();
         Globals.mc.gameMode.getPlayerMode().updatePlayerAbilities(abilities);
         abilities.setFlyingSpeed(0.05F);
         Globals.mc.player.setDeltaMovement(0.0, 0.0, 0.0);
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (BaritonePathHelper.baritoneController.isPathing()) {
         this.currentSpeed = 0.0;
         this.pauseTicks = 4;
      } else if (this.pauseTicks > 0) {
         this.pauseTicks--;
      } else {
         if ((Boolean)this.antiKick.getValue() && !Globals.mc.player.onGround()) {
            this.antiKickTicks++;
            if (Globals.mc.player.tickCount % 20 == 0) {
               this.antiKickTicks = 0;
            }

            Globals.mc.player.setDeltaMovement(Globals.mc.player.getDeltaMovement().x, this.getAntiKickY(), Globals.mc.player.getDeltaMovement().z);
         }
      }
   }
}
