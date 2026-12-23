package org.rusherhack.client.impl.module.world;
import java.util.function.Predicate;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class SelfBlock extends ToggleableModule {
   private final EnumSetting<SelfBlockMode> mode = new EnumSetting<>("Mode", SelfBlockMode.INSTANT);
   private long enableTime;
   private final BooleanSetting skulls = new BooleanSetting("Skulls", true);
   private final BooleanSetting only = new BooleanSetting("Only", true);
   private boolean readyToPlace;
   private final BooleanSetting enderChests = new BooleanSetting("EnderChests", true);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final BooleanSetting insideCheck = new BooleanSetting("InsideCheck", true);
   private final BooleanSetting obsidian = new BooleanSetting("Obsidian", true);
   private BlockPos blockPos;
   private final BooleanSetting center = new BooleanSetting("Center", false);
   private static final long j = 5000L;

   @Override
   public void onDisable() {
      this.readyToPlace = false;
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      if (receive.getPacket() instanceof ClientboundPlayerPositionPacket) {
         this.toggle();
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (System.currentTimeMillis() - this.enableTime >= j) {
         this.sendNotification(NotificationType.ERROR, "Timed out!");
         this.toggle();
      } else {
         if (this.mode.getValue().equals(SelfBlockMode.NORMAL)) {
            int n;
            if ((n = this.findBlockSlot()) == -1) {
               this.sendNotification(NotificationType.INFO, "You do not have any blocks in your hotbar!");
               this.toggle();
               return;
            }

            Item item;
            VoxelShape shape;
            if (((item = Globals.mc.player.inventoryMenu.getSlot(n).getItem().getItem()) instanceof BlockItem
                     ? (shape = ((BlockItem)item).getBlock().defaultBlockState().getCollisionShape(Globals.mc.level, this.blockPos))
                     : (shape = Shapes.block()))
                  .isEmpty()
               || Globals.mc.level.noCollision(shape.bounds().move(this.blockPos))) {
               if (!this.readyToPlace) {
                  this.readyToPlace = true;
                  return;
               }

               this.placeAndLagback(n, false);
            }
         }
      }
   }

   private Vec3 findLagbackPos() {
      Vec3 vec = Globals.mc.player.position();
      int n = 0;
      Vec3 vec2 = vec.add(0.0, 1.0, 0.0);

      BlockPos pos;
      BlockPos pos2;
      do {
         int n2;
         switch (n) {
            case 0:
               vec2 = vec.add(2.5, 0.0, 0.0);
               n2 = n;
               break;
            case 1:
               vec2 = vec.add(-2.5, 0.0, 0.0);
               n2 = n;
               break;
            case 2:
               vec2 = vec.add(0.0, 0.0, 2.5);
               n2 = n;
               break;
            case 3:
               vec2 = vec.add(0.0, 0.0, -2.5);
            default:
               n2 = n;
         }

         if (n2 == 3) {
            return vec2;
         }

         n++;
         pos2 = (pos = WorldUtils.getBlockPos(vec2).above()).above();
      } while (
         Globals.mc.level.getBlockState(pos).isCollisionShapeFullBlock(Globals.mc.level, pos)
            || Globals.mc.level.getBlockState(pos2).isCollisionShapeFullBlock(Globals.mc.level, pos2)
      );

      return vec2;
   }

   public SelfBlock() {
      super("SelfBlock", "Glitches you inside of a block", ModuleCategory.WORLD);
      this.enableTime = System.currentTimeMillis();
      this.blockPos = BlockPos.ZERO;
      this.readyToPlace = false;
      this.setNotify(false);
      this.only.addSubSettings(this.obsidian, this.enderChests, this.skulls);
      this.registerSettings(this.insideCheck, this.rotate, this.center, this.only);
   }

   private void placeAndLagback(int n, boolean flag) {
      InteractionHand hand = n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
      int n2 = InventoryUtils.getSelectedHotbarSlot();
      if (hand == InteractionHand.MAIN_HAND) {
         InventoryUtils.setHotbarSlot(n - 36);
      }

      if (!flag && (Boolean)this.rotate.getValue()) {
         Globals.mc.player.connection.send(new Rot(Globals.mc.player.getYRot(), 90.0F, Globals.mc.player.onGround(), Globals.mc.player.horizontalCollision));
      }

      BlockPos pos = this.blockPos.below();
      BlockHitResult hit = new BlockHitResult(RaycastHelper.getFaceCenter(pos, Direction.UP), Direction.UP, pos, false);
      InteractionHelper.placeBlock(hit, hand, true);
      InventoryUtils.setHotbarSlot(n2);
      Vec3 vec = this.findLagbackPos();
      Globals.mc.player.connection.send(new Pos(vec.x, vec.y, vec.z, false, Globals.mc.player.horizontalCollision));
   }

   @Override
   public void onEnable() {
      if (Globals.mc.player == null) {
         this.toggle();
      } else {
         BlockPos pos = Globals.mc.player.blockPosition().mutable();
         if (Math.abs(Globals.mc.player.getY() - Math.floor(Globals.mc.player.getY())) > 0.2) {
            pos = pos.above();
         }

         this.enableTime = System.currentTimeMillis();
         if ((Boolean)this.insideCheck.getValue() && Globals.mc.level.getBlockState(pos).isSolid()) {
            this.sendNotification(NotificationType.ERROR, "You are already inside of a block!", this.insideCheck.hashCode());
            this.toggle();
         } else if (!Globals.mc.player.onGround()) {
            this.sendNotification(NotificationType.ERROR, "You must be on the ground to toggle this!");
            this.toggle();
         } else {
            int n;
            if ((n = this.findBlockSlot()) == -1) {
               this.sendNotification(NotificationType.ERROR, "You do not have any blocks in your hotbar!");
               this.toggle();
            } else {
               if ((Boolean)this.center.getValue()) {
                  double d = pos.getX() + 0.5;
                  double d2 = pos.getZ() + 0.5;
                  Globals.mc.player.setPos(d, Globals.mc.player.getY(), d2);
                  ClientPacketListener clientPacketListener = Globals.mc.player.connection;
                  double y = Globals.mc.player.getY();
                  clientPacketListener.send(new Pos(d, y, d2, true, Globals.mc.player.horizontalCollision));
               }

               this.blockPos = pos.immutable();
               switch ((SelfBlockMode)this.mode.getValue()) {
                  case NORMAL:
                     Globals.mc.player.jumpFromGround();
                     this.readyToPlace = false;
                     return;
                  case INSTANT:
                     Globals.mc
                        .player
                        .connection
                        .send(
                           new Pos(
                              Globals.mc.player.getX(), Globals.mc.player.getY() + 0.42, Globals.mc.player.getZ(), false, Globals.mc.player.horizontalCollision
                           )
                        );
                     Globals.mc
                        .player
                        .connection
                        .send(
                           new Pos(
                              Globals.mc.player.getX(),
                              Globals.mc.player.getY() + 0.753,
                              Globals.mc.player.getZ(),
                              false,
                              Globals.mc.player.horizontalCollision
                           )
                        );
                     Globals.mc
                        .player
                        .connection
                        .send(
                           new Pos(
                              Globals.mc.player.getX(), Globals.mc.player.getY() + 1.0, Globals.mc.player.getZ(), false, Globals.mc.player.horizontalCollision
                           )
                        );
                     if ((Boolean)this.rotate.getValue()) {
                        Globals.mc
                           .player
                           .connection
                           .send(
                              new PosRot(
                                 Globals.mc.player.getX(),
                                 Globals.mc.player.getY() + 1.16,
                                 Globals.mc.player.getZ(),
                                 Globals.mc.player.getYRot(),
                                 90.0F,
                                 false,
                                 Globals.mc.player.horizontalCollision
                              )
                           );
                     } else {
                        Globals.mc
                           .player
                           .connection
                           .send(
                              new Pos(
                                 Globals.mc.player.getX(),
                                 Globals.mc.player.getY() + 1.16,
                                 Globals.mc.player.getZ(),
                                 false,
                                 Globals.mc.player.horizontalCollision
                              )
                           );
                     }

                     Globals.mc.player.setPos(Globals.mc.player.getX(), Globals.mc.player.getY() + 1.16, Globals.mc.player.getZ());
                     this.placeAndLagback(n, (Boolean)this.rotate.getValue());
                     Globals.mc.player.setPos(Globals.mc.player.getX(), Globals.mc.player.getY() - 1.16, Globals.mc.player.getZ());
               }
            }
         }
      }
   }

   private int findBlockSlot() {
      int n;
      int n2;
      label29: {
         n = -1;
         if ((Boolean)this.only.getValue()) {
            if ((Boolean)this.obsidian.getValue()) {
               n = InventoryUtils.findItem(Items.OBSIDIAN, true, true);
            }

            if (n == -1 && (Boolean)this.enderChests.getValue()) {
               n = InventoryUtils.findItem(Items.ENDER_CHEST, true, true);
            }

            if (n == -1 && (Boolean)this.skulls.getValue()) {
               Predicate predicate = a -> {
                  ItemStack stack = (ItemStack)a;
                  Item item;
                  if ((item = stack.getItem()) instanceof BlockItem && ((BlockItem)item).getBlock() instanceof AbstractSkullBlock) {
                     return true;
                  } else {
                     return false;
                  }
               };
               n2 = n = InventoryUtils.findItem(predicate, true, true);
               break label29;
            }
         } else {
            Predicate<ItemStack> predicate2 = a2 -> a2.getItem() instanceof BlockItem;
            n = InventoryUtils.findItem(predicate2, true, true);
         }

         n2 = n;
      }

      if (n2 < 36) {
         return -1;
      } else {
         return n;
      }
   }
}