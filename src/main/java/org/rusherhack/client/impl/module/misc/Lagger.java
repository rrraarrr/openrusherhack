package org.rusherhack.client.impl.module.misc;
import java.util.Iterator;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.StatusOnly;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.system.IServerState;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class Lagger extends ToggleableModule {
   private final EnumSetting<LaggerMode> mode = new EnumSetting<>("Mode", LaggerMode.SWAP);
   private final NumberSetting<Integer> packets;

   public Lagger() {
      super("Lagger", "Spam servers with packets", ModuleCategory.MISC);
      Integer n = 500;
      this.packets = new NumberSetting<>("Packets", n, 1, 5000);
      this.registerSettings(this.mode, this.packets);
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      this.toggle();
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      int n;
      int n2;
      int n3;
      int n4;
      int n5;
      int n6;
      int n7;
      int n8;
      int n9;
      switch ((LaggerMode)this.mode.getValue()) {
         case SWAP:
            for (n = 0; n < this.packets.getValue(); ) {
               n++;
               Globals.mc.player.connection.send(new ServerboundPlayerActionPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
            }
            break;
         case TEST:
            double x = Globals.mc.player.getX();
            double y = Globals.mc.player.getY();
            double z = Globals.mc.player.getZ();
            Pos pos = new Pos(x, y, z, true, Globals.mc.player.horizontalCollision);
            x = Globals.mc.player.getX();
            y = Globals.mc.player.getY() + 1.0E-9;
            z = Globals.mc.player.getZ();
            Pos pos2 = new Pos(x, y, z, true, Globals.mc.player.horizontalCollision);

            int n10;
            for (n10 = 0; n10 < this.packets.getValue() / 2; ) {
               Globals.mc.player.connection.send(pos);
               n10++;
               Globals.mc.player.connection.send(pos2);
            }
            break;
         case HAND:
            for (n2 = 0; n2 < this.packets.getValue(); ) {
               n2++;
               Globals.mc.player.connection.send(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
            }
            break;
         case ARMOR:
            for (int i = n3 = 0; i < this.packets.getValue(); i = ++n3) {
               int n11;
               for (i = n11 = 9; i <= 44; i = ++n11) {
                  ItemStack stack;
                  if ((stack = Globals.mc.player.inventoryMenu.getSlot(n11).getItem()) != ItemStack.EMPTY && ItemUtils.isArmor(stack)) {
                     i = stack.getCount();
                     if (i == 1) {
                        InventoryUtils.clickSlot(n11, true);
                     }
                  }
               }

               int n12;
               for (i = n12 = 5; i <= 8; i = ++n12) {
                  ItemStack stack2;
                  if ((stack2 = Globals.mc.player.inventoryMenu.getSlot(n12).getItem()) != ItemStack.EMPTY && ItemUtils.isArmor(stack2)) {
                     i = stack2.getCount();
                     if (i == 1) {
                        InventoryUtils.clickSlot(n12, true);
                     }
                  }
               }
            }
            break;
         case SIGN:
            String str = "RUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACK";

            int n13;
            for (n13 = 0; n13 < this.packets.getValue(); n13++) {
               Iterator it = WorldUtils.getBlockEntities(false).iterator();

               while (it.hasNext()) {
                  BlockEntity blockEntity;
                  if ((blockEntity = (BlockEntity)it.next()) instanceof SignBlockEntity) {
                     SignBlockEntity signBlockEntity = (SignBlockEntity)blockEntity;
                     ClientPacketListener clientPacketListener = Globals.mc.player.connection;
                     BlockPos pos3 = signBlockEntity.getBlockPos();
                     clientPacketListener.send(
                        new ServerboundSignUpdatePacket(
                           pos3,
                           true,
                           "RUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACK",
                           "RUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACK",
                           "RUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACK",
                           "RUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACKRUSHERHACK"
                        )
                     );
                  }
               }
            }
            break;
         case SWITCH:
            for (n4 = 0; n4 < this.packets.getValue() / 4; ) {
               Globals.mc.player.connection.send(new ServerboundSetCarriedItemPacket(2));
               Globals.mc.player.connection.send(new StatusOnly(true, Globals.mc.player.horizontalCollision));
               Globals.mc.player.connection.send(new ServerboundSetCarriedItemPacket(2));
               n4++;
               Globals.mc.player.connection.send(new StatusOnly(true, Globals.mc.player.horizontalCollision));
            }
         case PAYLOAD:
         default:
            break;
         case USE:
            for (n5 = 0; n5 < this.packets.getValue(); ) {
               ClientPacketListener clientPacketListener2 = Globals.mc.player.connection;
               InteractionHand hand = InteractionHand.MAIN_HAND;
               float f = RusherHackAPI.getServerState().getPlayerYaw();
               IServerState serverState = RusherHackAPI.getServerState();
               n5++;
               clientPacketListener2.send(new ServerboundUseItemPacket(hand, 0, f, serverState.getPlayerPitch()));
            }
            break;
         case SPRINT:
            for (n6 = 0; n6 < this.packets.getValue(); ) {
               Globals.mc
                  .player
                  .connection
                  .send(
                     new ServerboundPlayerCommandPacket(
                        Globals.mc.player, net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.START_SPRINTING
                     )
                  );
               n6++;
               Globals.mc
                  .player
                  .connection
                  .send(
                     new ServerboundPlayerCommandPacket(
                        Globals.mc.player, net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.STOP_SPRINTING
                     )
                  );
            }
            break;
         case BREAK:
            for (n7 = 0; n7 < this.packets.getValue(); ) {
               Globals.mc
                  .player
                  .connection
                  .send(new ServerboundPlayerActionPacket(Action.START_DESTROY_BLOCK, Globals.mc.player.blockPosition(), Direction.DOWN));
               ClientPacketListener clientPacketListener3 = Globals.mc.player.connection;
               Action action = Action.STOP_DESTROY_BLOCK;
               BlockPos pos4 = Globals.mc.player.blockPosition();
               n7++;
               clientPacketListener3.send(new ServerboundPlayerActionPacket(action, pos4, Direction.DOWN));
            }
            break;
         case ELYTRA:
            for (n8 = 0; n8 < this.packets.getValue(); ) {
               n8++;
               Globals.mc
                  .player
                  .connection
                  .send(
                     new ServerboundPlayerCommandPacket(
                        Globals.mc.player, net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.START_FALL_FLYING
                     )
                  );
            }
            break;
         case BOAT:
            for (n9 = 0; n9 < this.packets.getValue(); ) {
               n9++;
               Globals.mc.player.connection.send(new ServerboundPaddleBoatPacket(true, true));
            }
      }
   }
}
