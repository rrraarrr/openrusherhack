package org.rusherhack.client.impl.module.movement;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.util.Mth;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.entity.IMixinLocalPlayer;
import org.rusherhack.client.api.accessors.packet.IMixinServerboundMovePlayerPacket;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.player.EventTravel;
import org.rusherhack.client.api.events.player.EventTravel$Action;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput;
import org.rusherhack.client.api.utils.objects.PlayerInput$Builder;
import org.rusherhack.client.impl.events.game.EventKeyMappingDown;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class Sprint extends ToggleableModule {
   private final BooleanSetting strict = new BooleanSetting("Strict", "Bypass stricter anticheats", true);
   private float targetYaw;
   private final BooleanSetting autoJump = new BooleanSetting("AutoJump", false);
   private PlayerInput playerInput;
   public static Sprint INSTANCE;
   private final BooleanSetting water = new BooleanSetting("Water", false);
   private int sprintTicks;
   public final BooleanSetting omnidirectional = new BooleanSetting("Omnidirectional", "Lets you sprint in all directions", false);

   @Subscribe
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (!this.canSprint()) {
         this.sprintTicks = 0;
      } else {
         if (((IMixinLocalPlayer)Globals.mc.player).invokeCanStartSprinting() && !(Boolean)this.strict.getValue() && (Boolean)this.omnidirectional.getValue()) {
            Globals.mc.player.setSprinting(true);
         }

         if (this.playerInput != null && this.playerInput.hasHorizontalInput()) {
            if ((Boolean)this.omnidirectional.getValue() && (Boolean)this.strict.getValue()) {
               event.setYaw(this.wrapYaw(event.getYaw()));
            }

            this.sprintTicks++;
         } else {
            this.sprintTicks = 0;
         }
      }
   }

   public boolean canSprint() {
      if (Globals.mc.player == null) {
         return false;
      }

      if (RusherHackClient.rusherHackClient.getRotationManager().isMoveFixActive()
         || Globals.mc.player.isFallFlying()
         || Safewalk.isStrictAtEdge()
         || !(Boolean)this.water.getValue() && (Globals.mc.player.isInWater() || Globals.mc.player.isInLava())) {
         return false;
      }

      return true;
   }

   public boolean shouldSprint() {
      if (!this.canSprint()) {
         return false;
      }

      label18: {
         if (PlayerUtils.getInput().hasHorizontalInput()) {
            if (!(Boolean)this.strict.getValue()) {
               break label18;
            }

            if (this.sprintTicks > 1) {
               break label18;
            }
         }

         return false;
      }

      return true;
   }

   @Subscribe
   private void onKeyMappingDown(EventKeyMappingDown event) {
      if (this.canSprint()) {
         if (event.getKeyMapping().equals(Globals.mc.options.keySprint) && (!(Boolean)this.omnidirectional.getValue() || (Boolean)this.strict.getValue())) {
            event.setDown(true);
         }

         if (event.getKeyMapping().equals(Globals.mc.options.keyJump)
            && (Boolean)this.autoJump.getValue()
            && Globals.mc.player.onGround()
            && (PlayerUtils.getInput().hasHorizontalInput() || AutoWalk.INSTANCE.shouldWalk())
            && this.sprintTicks > 2) {
            event.setDown(true);
         }
      }
   }

   @Subscribe
   private void onInputTick(EventInputTick event) {
      PlayerInput$Builder text = event.getInput();
      this.playerInput = text.build();
      boolean flag = !(!text.forward() && !text.backwards() && !text.left() && !text.right());

      if ((Boolean)this.omnidirectional.getValue() && (Boolean)this.strict.getValue() && flag && this.canSprint()) {
         this.targetYaw = this.getMoveYaw(this.playerInput);
         text.forward(true).backwards(false).left(false).right(false);
      }
   }

   public Sprint() {
      super("Sprint", "Automatically sprint", ModuleCategory.MOVEMENT);
      this.sprintTicks = 0;
      INSTANCE = this;
      this.omnidirectional.addSubSettings(new Setting[]{this.strict});
      this.registerSettings(this.water, this.autoJump, this.omnidirectional);
   }

   public float getMoveYaw(PlayerInput playerInput2) {
      float f2 = playerInput2.y();
      float f3 = playerInput2.x();
      float f4 = Globals.mc.player.getYRot();
      if (f2 != 0.0F) {
         float f5;
         if (f3 > 0.0F) {
            f4 += 90.0F * (f2 > 0.0F ? -0.5F : (f2 < 0.0F ? 0.5F : 0.0F));
            f5 = f2;
         } else {
            if (f3 < 0.0F) {
               f4 += -90.0F * (f2 > 0.0F ? -0.5F : (f2 < 0.0F ? 0.5F : 0.0F));
            }

            f5 = f2;
         }

         if (f5 < 0.0F) {
            float f6;
            return f6 = f4 + 180.0F;
         }
      } else {
         if (f3 > 0.0F) {
            float f7;
            return f7 = f4 - 90.0F;
         }

         if (f3 < 0.0F) {
            f4 += 90.0F;
         }
      }

      return f4;
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      ServerboundMovePlayerPacket packet2;
      if ((packet = send.getPacket()) instanceof ServerboundMovePlayerPacket
         && (packet2 = (ServerboundMovePlayerPacket)packet).hasRotation()
         && this.playerInput != null
         && this.playerInput.hasHorizontalInput()
         && (Boolean)this.omnidirectional.getValue()
         && (Boolean)this.strict.getValue()
         && this.canSprint()) {
         ((IMixinServerboundMovePlayerPacket)packet2).setYaw(this.wrapYaw(packet2.getYRot(Globals.mc.player.getYRot())));
      }
   }

   @Subscribe
   private void onTravel(EventTravel event) {
      if (this.canSprint() && (Boolean)this.omnidirectional.getValue()) {
         if ((Boolean)this.strict.getValue()) {
            if (this.playerInput != null && this.playerInput.hasHorizontalInput()) {
               event.setYaw(this.wrapYaw(event.getYaw()));
               return;
            }
         } else {
            PlayerInput playerInput2;
            if ((playerInput2 = PlayerUtils.getInput()).hasHorizontalInput() && event.getAction().equals(EventTravel$Action.JUMP)) {
               event.setYaw(this.getMoveYaw(playerInput2));
            }
         }
      }
   }

   private float wrapYaw(float f2) {
      return f2 + Mth.wrapDegrees(this.targetYaw - f2);
   }
}
