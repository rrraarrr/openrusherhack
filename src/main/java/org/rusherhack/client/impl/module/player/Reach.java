package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.util.enums.ReachMode;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.packet.IMixinServerboundInteractPacket;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class Reach extends ToggleableModule {
   public final EnumSetting<ReachMode> mode = new EnumSetting<>("Mode", ReachMode.NORMAL);
   public final NumberSetting<Float> blockReach = new NumberSetting<>("BlockReach", 6.0F, 0.1F, 6.0F).setVisibility(() -> this.mode.getValue() == ReachMode.NORMAL);
   public static Reach INSTANCE;
   public final NumberSetting<Float> entityReach = new NumberSetting<>("EntityReach", 6.0F, 0.1F, 6.0F).setVisibility(() -> {
      if (this.mode.getValue() == ReachMode.NORMAL) {
         return true;
      } else {
         return false;
      }
   });

   public Reach() {
      super("Reach", "Extends your interaction distance", ModuleCategory.PLAYER);
      INSTANCE = this;
      this.registerSettings(this.mode, this.entityReach, this.blockReach);
   }

   @Subscribe(stage = Stage.ALL)
   private void onPacketSend(EventPacket$Send send) {
      if (this.mode.getValue() == ReachMode.INFINITE) {
         Vec3 vec = Vec3.ZERO;
         double d = 69420.0;
         Packet packet;
         Vec3 vec2;
         if ((packet = send.getPacket()) instanceof ServerboundPlayerActionPacket) {
            ServerboundPlayerActionPacket packet2;
            if ((packet2 = (ServerboundPlayerActionPacket)packet).getPos() == BlockPos.ZERO) {
               return;
            }

            vec = RaycastHelper.getFaceCenter(packet2.getPos(), packet2.getDirection());
            d = PlayerUtils.getBlockReach();
            vec2 = vec;
         } else {
            Packet packet3;
            if ((packet3 = send.getPacket()) instanceof ServerboundUseItemOnPacket) {
               vec = ((ServerboundUseItemOnPacket)packet3).getHitResult().getLocation();
               d = PlayerUtils.getBlockReach();
               vec2 = vec;
            } else {
               Packet packet4;
               if ((packet4 = send.getPacket()) instanceof ServerboundInteractPacket) {
                  ServerboundInteractPacket packet5 = (ServerboundInteractPacket)packet4;
                  Entity entity;
                  if ((entity = Globals.mc.level.getEntity(((IMixinServerboundInteractPacket)packet5).getEntityId())) == null) {
                     return;
                  }

                  vec = RaycastHelper.getClosestPointOnEntity(entity, false);
                  d = PlayerUtils.getEntityReach();
               }

               vec2 = vec;
            }
         }

         if (vec2 != Vec3.ZERO && RotationHelper.eyeDistanceTo(vec) > d) {
            if (send.getStage() == Stage.POST) {
               vec = Globals.mc.player.position();
            }

            Globals.mc.player.connection.send(new Pos(vec.x, vec.y, vec.z, Globals.mc.player.onGround(), Globals.mc.player.horizontalCollision));
         }
      }
   }
}
