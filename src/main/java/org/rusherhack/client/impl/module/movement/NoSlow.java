package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.impl.util.switchmap.NoSlowSwitchMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.events.game.EventBlockFriction;
import org.rusherhack.client.impl.events.game.EventBlockSpeedFactor;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class NoSlow extends ToggleableModule {
   private final BooleanSetting ice = new BooleanSetting("Ice", false);
   private final BooleanSetting soulSand = new BooleanSetting("SoulSand", false);
   public boolean active;
   private final BooleanSetting slimeBlocks = new BooleanSetting("SlimeBlocks", false);
   public static NoSlow INSTANCE;
   private final BooleanSetting blocks = new BooleanSetting("Blocks", true);
   private final EnumSetting<NoSlowMode> mode = new EnumSetting<>("Mode", NoSlowMode.NEW_GRIM);
   private final BooleanSetting items = new BooleanSetting("Items", true);
   private final BooleanSetting webs = new BooleanSetting("Webs", true);
   private final BooleanSetting sneak = new BooleanSetting("Sneak", false);

   @Override
   public void onDisable() {
      this.active = false;
   }

   @Subscribe
   private void onMove(EventMove event) {
      if ((Boolean)this.blocks.getValue() && (Boolean)this.webs.getValue() && PlayerUtils.isStuck()) {
         Globals.mc.player.makeStuckInBlock(null, Vec3.ZERO);
         if (this.mode.getValue() == NoSlowMode.GRIM) {
            for (Iterator it = this.getStuckBlocks().iterator(); it.hasNext(); ) {
               BlockPos pos = (BlockPos)it.next();
               Globals.mc.player.connection.send(new ServerboundPlayerActionPacket(Action.STOP_DESTROY_BLOCK, pos, Direction.DOWN));
            }
         }
      }
   }

   @Subscribe(priority = -100)
   private void onInputTick(EventInputTick event) {
      this.active = false;
      if (!Globals.mc.player.isPassenger()) {
         if ((Boolean)this.items.getValue() && Globals.mc.player.isUsingItem()) {
            label34:
            switch ((NoSlowMode)this.mode.getValue()) {
               case NEW_GRIM:
                  if (Globals.mc.player.getTicksUsingItem() <= 2
                     || Globals.mc.player.getTicksUsingItem() % 3 == 0
                     || Globals.mc.player.getTicksUsingItem() % 7 == 0) {
                     return;
                  }
                  break;
               case GRIM:
                  switch (NoSlowSwitchMap.ints[Globals.mc.player.getUsedItemHand().ordinal()]) {
                     case 1:
                        InteractionHand hand = InteractionHand.OFF_HAND;
                        if (InteractionHelper.canUseItem(Globals.mc.player.getItemInHand(hand), null)) {
                           return;
                        }

                        Globals.mc
                           .player
                           .connection
                           .send(
                              new ServerboundUseItemPacket(
                                 hand, 0, RusherHackAPI.getServerState().getPlayerYaw(), RusherHackAPI.getServerState().getPlayerPitch()
                              )
                           );
                        break label34;
                     case 2:
                        ClientPacketListener clientPacketListener = Globals.mc.player.connection;
                        int n = InventoryUtils.getSelectedHotbarSlot() % 8;
                        clientPacketListener.send(new ServerboundSetCarriedItemPacket(n + 1));
                        Globals.mc.player.connection.send(new ServerboundSetCarriedItemPacket(InventoryUtils.getSelectedHotbarSlot()));
                     default:
                        break label34;
                  }
               case NCP:
                  Globals.mc.player.connection.send(new ServerboundSetCarriedItemPacket(InventoryUtils.getSelectedHotbarSlot()));
            }

            this.active = true;
         }
      }
   }

   @Subscribe
   private void onBlockSpeedFactor(EventBlockSpeedFactor event) {
      if ((Boolean)this.blocks.getValue()) {
         if ((Boolean)this.soulSand.getValue() && event.getBlock().equals(Blocks.SOUL_SAND)) {
            event.setSpeedFactor(1.0F);
         }
      }
   }

   public boolean isActive() {
      if (this.isToggled() && this.active) {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe
   private void onBlockFriction(EventBlockFriction event) {
      if ((Boolean)this.blocks.getValue()) {
         boolean flag = !(!(Boolean)this.ice.getValue()
            || !(event.getBlock() instanceof IceBlock)
               && !event.getBlock().equals(Blocks.PACKED_ICE)
               && !event.getBlock().equals(Blocks.FROSTED_ICE)
               && !event.getBlock().equals(Blocks.BLUE_ICE));

         boolean flag2 = flag;
         if (flag2) {
            event.setFriction(0.6F);
         } else {
            if ((Boolean)this.slimeBlocks.getValue() && event.getBlock().equals(Blocks.SLIME_BLOCK)) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag3 = flag;
            if (flag3) {
               event.setFriction(0.6F);
            }
         }
      }
   }

   public NoSlow() {
      super("NoSlow", "Removes item slow down", ModuleCategory.MOVEMENT);
      INSTANCE = this;
      this.blocks.addSubSettings(this.ice, this.webs, this.soulSand, this.slimeBlocks);
      this.registerSettings(this.mode, this.items, this.blocks, this.sneak);
   }

   private List<BlockPos> getStuckBlocks() {
      ArrayList list = new ArrayList();
      AABB box;
      Iterator it = BlockPos.betweenClosed(
            Mth.floor((box = Globals.mc.player.getBoundingBox()).minX - 1.0),
            Mth.floor(box.minY - 1.0),
            Mth.floor(box.minZ - 1.0),
            Mth.floor(box.maxX + 1.0),
            Mth.floor(box.maxY + 1.0),
            Mth.floor(box.maxZ + 1.0)
         )
         .iterator();

      label34:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            BlockPos pos = (BlockPos)it.next();
            if (!Globals.mc.player.getBoundingBox().intersects(new AABB(pos))) {
               it2 = it;
            } else {
               if (pos.getY() > WorldUtils.getMaxY()) {
                  continue label34;
               }

               if (pos.getY() < WorldUtils.getMinY()) {
                  it2 = it;
               } else {
                  Block block;
                  if (!((block = Globals.mc.level.getBlockState(pos).getBlock()) instanceof PowderSnowBlock)
                     && !(block instanceof SweetBerryBushBlock)
                     && !(block instanceof WebBlock)) {
                     it2 = it;
                  } else {
                     list.add(pos.immutable());
                     it2 = it;
                  }
               }
            }
         }

         return list;
      }
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   public boolean shouldKeepSneaking() {
      if (this.isToggled() && (Boolean)this.sneak.getValue()) {
         return true;
      } else {
         return false;
      }
   }
}
