package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.manager.RotationManager;
import org.rusherhack.client.impl.util.switchmap.PhaseSwitchMap;
import org.rusherhack.client.impl.module.movement.Speed;

import java.util.Comparator;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.Predicate;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.internal.EventKeybindPress;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.events.player.EventMove$Mount;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.system.IRotationManager;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput;
import org.rusherhack.client.impl.events.game.EventPlayerPush;
import org.rusherhack.client.impl.events.game.PushType;
import org.rusherhack.client.impl.events.game.EventBlockCollisionShape;
import org.rusherhack.client.impl.events.game.render.EventRenderHurtCam;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class Phase extends ToggleableModule {
   private final Timer timer = new Timer();
   private final EnumSetting<PhaseMode> mode = new EnumSetting<>("Mode", PhaseMode.PEARL);
   private boolean queryingCollisions;
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 1.0F, 0.1F, 5.0F).setVisibility(() -> {
      if (this.mode.getValue() != PhaseMode.PEARL) {
         return true;
      } else {
         return false;
      }
   });
   private boolean pendingPearl;
   private final BindSetting throwSetting = new BindSetting("Throw", "Key to throw the pearl", NullKey.INSTANCE).setVisibility(() -> {
      if (this.mode.getValue() == PhaseMode.PEARL) {
         return true;
      } else {
         return false;
      }
   });

   @Subscribe
   private void onMoveMount(EventMove$Mount mount) {
      if (this.mode.getValue() == PhaseMode.SAND && !this.getCollidingBlocks(mount.getEntity(), mount.getEntity().getBoundingBox()).isEmpty()) {
         mount.getEntity().noPhysics = true;
         this.handleMove(mount);
      }
   }

   public Phase() {
      super("Phase", "Phase through blocks", ModuleCategory.PLAYER);
      this.registerSettings(this.mode, this.speed, this.throwSetting);
   }

   @Subscribe
   private void onMove(EventMove event) {
      if (this.mode.getValue() == PhaseMode.SAND && !this.getCollidingBlocks(Globals.mc.player, Globals.mc.player.getBoundingBox()).isEmpty()) {
         Globals.mc.player.noPhysics = true;
         this.handleMove(event);
      }
   }

   @Subscribe(stage = Stage.ALL, priority = -997)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (this.mode.getValue() == PhaseMode.PEARL && Globals.mc.player.getControlledVehicle() == null) {
         if (this.pendingPearl) {
            Predicate<ItemStack> predicate = a -> {
ItemStack stack = a;
               Item item;
               if ((item = stack.getItem()) instanceof EnderpearlItem && !Globals.mc.player.getCooldowns().isOnCooldown(stack)) {
                  return true;
               } else {
                  return false;
               }
            };
            int n;
            if ((n = InventoryUtils.findItem(predicate, true, true)) == -1) {
               int n2 = 3 & 4;
               this.sendNotification(NotificationType.ERROR, "You have no ender pearls!");
               this.pendingPearl = (n2 != 0);
            } else {
               SortedSet sortedSet;
               if ((sortedSet = this.getCollidingBlocks(
                     Globals.mc.player, Globals.mc.player.getBoundingBox().setMaxY(Globals.mc.player.getBoundingBox().minY + 1.0).inflate(0.5, -0.1, 0.5)
                  ))
                  .isEmpty()) {
                  this.sendNotification(NotificationType.ERROR, "You are not standing against a block!");
                  this.pendingPearl = false;
               } else {
                  BlockPos pos = (BlockPos)sortedSet.first();
                  RotationManager rotationManager = (RotationManager)RusherHackAPI.getRotationManager();
                  switch (PhaseSwitchMap.ints[event.getStage().ordinal()]) {
                     case 1:
                        float[] floats = RotationUtils.getRotations(pos.getCenter());
                        float f;
                        float f2 = f = 90.0F;

                        while (true) {
                           if (!(f2 > floats[1])) {
                              break;
                           }

                           if (rotationManager.raycastBlock(pos, floats[0], f).getType() != Type.MISS) {
                              floats[1] = f;
                              break;
                           }

                           f2 = --f;
                        }

                        IRotationManager rotationManager2 = RusherHackAPI.getRotationManager();
                        float f3 = floats[0];
                        rotationManager2.updateRotation(f3, floats[1]);
                        return;
                     case 2:
                        if (!rotationManager.isLookingAt(pos)) {
                           return;
                        } else {
                           InteractionHand hand = n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                           int n3 = InventoryUtils.getSelectedHotbarSlot();
                           if (n < 36) {
                              InventoryUtils.swapSlots(n, n3);
                           } else if (hand == InteractionHand.MAIN_HAND) {
                              InventoryUtils.setHotbarSlot(n - 36);
                           }

                           Globals.mc.gameMode.useItem(Globals.mc.player, hand);
                           Phase phase;
                           if (n < 36) {
                              InventoryUtils.swapSlots(n, n3);
                              phase = this;
                           } else {
                              if (hand == InteractionHand.MAIN_HAND) {
                                 InventoryUtils.setHotbarSlot(n3);
                              }

                              phase = this;
                           }

                           phase.pendingPearl = false;
                        }
                  }
               }
            }
         }
      }
   }

   private void handleMove(EventMove event) {
      PlayerInput text = PlayerUtils.getInput();
      event.setY(0.0);
      if (Globals.mc.isWindowActive()) {
         if (text.jumping()) {
            event.setY(this.speed.getValue() / 10.0F);
         }

         if (text.sneaking()) {
            event.setY(-this.speed.getValue() / 10.0F);
         }
      }
   }

   @Override
   public void onDisable() {
      this.pendingPearl = false;
   }

   @Subscribe
   private void onBlockCollisionShape(EventBlockCollisionShape event) {
      if (!this.queryingCollisions && this.mode.getValue() == PhaseMode.SAND) {
         Entity entity = Globals.mc.player.getControlledVehicle() != null ? Globals.mc.player.getControlledVehicle() : Globals.mc.player;
         if (!this.getCollidingBlocks(entity, entity.getBoundingBox()).isEmpty()) {
            event.setVoxelShape(Shapes.empty());
         }
      }
   }

   @Subscribe
   private void onPlayerPush(EventPlayerPush event) {
      if (event.getPushType() == PushType.BLOCK) {
         event.setCancelled(true);
      }
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.mode.getValue() != PhaseMode.PEARL) {
         if (Globals.mc.player.horizontalCollision && Globals.mc.options.keySprint.isDown()) {
            ClientPacketListener clientPacketListener = Globals.mc.player.connection;
            double x = Globals.mc.player.getX();
            double d = Globals.mc.player.getY() - 0.05;
            double z = Globals.mc.player.getZ();
            clientPacketListener.send(new Pos(x, d, z, true, Globals.mc.player.horizontalCollision));
            clientPacketListener = Globals.mc.player.connection;
            x = Globals.mc.player.getX();
            d = Globals.mc.player.getY();
            z = Globals.mc.player.getZ();
            clientPacketListener.send(new Pos(x, d, z, true, Globals.mc.player.horizontalCollision));
            clientPacketListener = Globals.mc.player.connection;
            x = Globals.mc.player.getX();
            d = Globals.mc.player.getY() - 0.05;
            z = Globals.mc.player.getZ();
            clientPacketListener.send(new Pos(x, d, z, true, Globals.mc.player.horizontalCollision));
         }

         if (this.mode.getValue() == PhaseMode.DOOR) {
            double d2 = Globals.mc.player.getDirection().getStepX() * 0.1;
            double d3 = Globals.mc.player.getDirection().getStepZ() * 0.1;
            if (Globals.mc.player.horizontalCollision && this.timer.passed(200.0)) {
               ClientPacketListener clientPacketListener2 = Globals.mc.player.connection;
               double x2 = Globals.mc.player.getX();
               double d4 = Globals.mc.player.getY() + 0.05;
               double z2 = Globals.mc.player.getZ();
               clientPacketListener2.send(new Pos(x2, d4, z2, true, Globals.mc.player.horizontalCollision));
               clientPacketListener2 = Globals.mc.player.connection;
               x2 = Globals.mc.player.getX() + d2 * 4.0;
               d4 = Globals.mc.player.getY();
               z2 = Globals.mc.player.getZ() + d3 * 4.0;
               clientPacketListener2.send(new Pos(x2, d4, z2, true, Globals.mc.player.horizontalCollision));
               clientPacketListener2 = Globals.mc.player.connection;
               x2 = Globals.mc.player.getX();
               d4 = Globals.mc.player.getY();
               z2 = Globals.mc.player.getZ();
               clientPacketListener2.send(new Pos(x2, d4, z2, true, Globals.mc.player.horizontalCollision));
               this.timer.reset();
            }
         }
      }
   }

   private SortedSet<BlockPos> getCollidingBlocks(Entity entity, AABB box) {
      TreeSet treeSet = new TreeSet<>(Comparator.comparingDouble(a -> {
         BlockPos pos = (BlockPos)a;
         Entity entity2 = entity;
         return entity2.distanceToSqr(Vec3.atCenterOf(pos));
      }));
      this.queryingCollisions = true;
      BlockCollisions blockCollisions;
      BlockCollisions blockCollisions2 = blockCollisions = new BlockCollisions<>(Globals.mc.level, entity, box, false, (a2, b) -> {
         VoxelShape shape = b;
         SortedSet sortedSet = treeSet;
         if (!shape.isEmpty()) {
            sortedSet.add(a2.immutable());
         }

         return null;
      });

      while (blockCollisions2.hasNext()) {
         blockCollisions2 = blockCollisions;
         blockCollisions.next();
      }

      this.queryingCollisions = false;
      return treeSet;
   }

   @Subscribe
   private void onRenderHurtCam(EventRenderHurtCam event) {
      if (Globals.mc.player.horizontalCollision) {
         event.setCancelled(true);
      }
   }

   @Subscribe
   private void onKeybindPress(EventKeybindPress event) {
      if (event.doesMatch((IKey)this.throwSetting.getValue())) {
         this.pendingPearl = true;
      }
   }
}