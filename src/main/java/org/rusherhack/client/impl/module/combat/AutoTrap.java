package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.util.LogoutSpotEntry;
import org.rusherhack.client.impl.module.movement.Speed;
import org.rusherhack.client.impl.module.player.AutoEat;
import org.rusherhack.client.impl.module.render.LogoutSpots;

import java.awt.Color;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.client.IMixinMultiPlayerGameMode;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.Timer;

public final class AutoTrap extends ToggleableModule {
   private BlockHitResult blockHitResult;
   private final NumberSetting<Float> placeRange = new NumberSetting<>("PlaceRange", 4.5F, 1.0F, 6.0F);
   private final BooleanSetting silent = new BooleanSetting("Silent", "Swap server side only", true);
   private final Timer timer = new Timer();
   private final Timer timer2 = new Timer();
   private final NumberSetting<Integer> moveDelay = new NumberSetting<>("MoveDelay", 10, 0, 20).setVisibility(() -> this.mode.getValue() == AutoTrapMode.ACTIVE);
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 180.0F, 20.0F, 180.0F).incremental(1.0);
   private final NumberSetting<Integer> placeDelay = new NumberSetting<>("PlaceDelay", 0, 0, 20);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final BooleanSetting swap = new BooleanSetting("Swap", "Automatically swaps to obsidian", true);
   private final BooleanSetting logoutSpots = new BooleanSetting("LogoutSpots", false);
   private final BooleanSetting antiStep = new BooleanSetting("AntiStep", false);
   private final BooleanSetting friendProtect = new BooleanSetting("FriendProtect", true);
   private final BooleanSetting strictDir = new BooleanSetting("StrictDir", true);
   private final EnumSetting<AutoTrapTiming> timing = new EnumSetting<>("Timing", "Rotation timing method used for placements", AutoTrapTiming.VANILLA);
   private int prevSlot;
   private Player player;
   private final EnumSetting<AutoTrapMode> mode = new EnumSetting<>("Mode", AutoTrapMode.ACTIVE);
   private final BooleanSetting ignoreSelf = new BooleanSetting("IgnoreSelf", true);
   private final NumberSetting<Float> enemyRange = new NumberSetting<>("EnemyRange", 5.0F, 0.0F, 6.0F);
   private final BooleanSetting dynamic = new BooleanSetting("Dynamic", false);
   private final EnumSetting<AutoTrapTrapType> trapType = new EnumSetting<>("TrapType", AutoTrapTrapType.NORMAL);
   private final NumberSetting<Float> wallRange = new NumberSetting<>("WallRange", 3.0F, 1.0F, 6.0F);
   private BlockPos blockPos;
   private final ColorSetting colorSetting;
   private SortedSet<BlockPos> trapPositions;
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private final BooleanSetting returnSetting = new BooleanSetting("Return", "Returns to the previous item you were holding", true).setVisibility(() -> !(Boolean)this.silent.getValue());

   private boolean canPlaceWithoutPlayer(BlockPos pos) {
      VoxelShape shape = Shapes.block().move(pos.getX(), pos.getY(), pos.getZ());
      Iterator it = Globals.mc.level.getEntities(null, shape.bounds()).iterator();

      label28:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            Entity entity;
            if (!(entity = (Entity)it.next()).equals(this.player)) {
               it2 = it;
            } else {
               if (entity.isRemoved()) {
                  continue label28;
               }

               if (entity.blocksBuilding) {
                  if (Shapes.joinIsNotEmpty(shape, Shapes.create(entity.getBoundingBox()), BooleanOp.AND)) {
                     return false;
                  }
                  continue label28;
               }

               it2 = it;
            }
         }

         return true;
      }
   }

   private boolean isMoving(Entity entity) {
      if (entity == null) {
         return false;
      }

      Vec3 vec;
      if ((vec = entity.getDeltaMovement()).x == 0.0 && !(vec.y > 0.0) && vec.z == 0.0) {
         return false;
      }

      return true;
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue()) {
         IRenderer3D renderer = event.getRenderer();
         renderer.begin(event.getMatrixStack());
         Iterator it = this.trapPositions.iterator();

         while (it.hasNext()) {
            BlockPos pos = (BlockPos)it.next();
            boolean flag = pos.equals(this.blockPos);
            renderer.drawBox(pos, flag, true, this.colorSetting.getValueRGB());
         }

         renderer.end();
      }
   }

   private SortedSet<BlockPos> computeTrapPositions(Player player2) {
      BlockPos pos = player2.blockPosition();
      if (Math.abs(player2.getY() - Math.floor(player2.getY())) > 0.2) {
         pos = pos.above();
      }

      TreeSet treeSet = new TreeSet<>(Comparator.comparingDouble(RaycastHelper::getDistanceToBlock));
      TreeSet treeSet2 = new TreeSet<>(Comparator.comparingDouble(RaycastHelper::getDistanceToBlock));
      HashSet set = new HashSet();
      set.add(pos);
      this.collectBasePositions(pos, treeSet2, set);
      BlockPos pos2 = (BlockPos)treeSet2.first();
      Iterator it = treeSet2.iterator();

      TreeSet treeSet3;
      while (true) {
         if (it.hasNext()) {
            BlockPos pos3;
            if (WorldUtils.isReplaceble((pos3 = (BlockPos)it.next()).above(2))) {
               continue;
            }

            pos2 = pos3;
            treeSet3 = treeSet2;
            break;
         }

         treeSet3 = treeSet2;
         break;
      }

      Iterator it2 = treeSet3.iterator();

      while (it2.hasNext()) {
         BlockPos pos4;
         if ((pos4 = (BlockPos)it2.next()).equals(pos2) || this.trapType.getValue() != AutoTrapTrapType.EXPOSED) {
            treeSet.add(pos4);
         }

         if (pos4.equals(pos2) || this.trapType.getValue() != AutoTrapTrapType.MINIMAL) {
            treeSet.add(pos4.above(1));
         }
      }

      treeSet.add(pos2.above(2));

      for (BlockPos pos5 : (Iterable<BlockPos>)set) {
         treeSet.add(pos5.above(2));
         if ((Boolean)this.antiStep.getValue()) {
            treeSet.add(pos5.above(3));
         }
      }

      treeSet.removeIf(a -> {
         if (!WorldUtils.isReplaceble((BlockPos)a)) {
            return true;
         } else {
            return false;
         }
      });
      return treeSet;
   }

   @Override
   public void onDisable() {
      if (Globals.mc.player != null && (Boolean)this.returnSetting.getValue() && this.prevSlot != -1) {
         InventoryUtils.setHotbarSlot(this.prevSlot);
      }
   }

   @Override
   public void onEnable() {
      this.trapPositions.clear();
      this.player = null;
      this.blockPos = null;
      this.prevSlot = -1;
   }

   public AutoTrap() {
      super("AutoTrap", "Automatically traps enemies with obsidian", ModuleCategory.COMBAT);
      ColorSetting colorSetting2 = new ColorSetting("Color", ColorUtils.transparency(Color.CYAN, 50));
      this.colorSetting = colorSetting2.setThemeSync(true);
      this.trapPositions = new TreeSet<>();
      this.prevSlot = -1;
      this.rotate.addSubSettings(this.speed, this.timing);
      this.swap.addSubSettings(this.silent, this.returnSetting);
      this.render.addSubSettings(new Setting[]{this.colorSetting});
      this.registerSettings(this.mode, this.moveDelay, this.trapType, this.friendProtect, this.ignoreSelf, this.logoutSpots, this.dynamic, this.antiStep, this.enemyRange, this.placeRange, this.wallRange, this.placeDelay, this.strictDir, this.rotate, this.swap, this.render);
   }

   private void placeBlock(BlockHitResult hit, int n) {
      if (this.timer2.ticksPassed(this.placeDelay.getValue())) {
         boolean flag;
         int n2;
         label47: {
            flag = false;
            BlockHitResult hit2;
            if ((hit2 = RusherHackAPI.getRotationManager().getLookRaycast(hit.getBlockPos())).getType() != Type.MISS) {
               if (hit.getDirection() == hit2.getDirection()) {
                  hit = hit2;
                  n2 = n;
                  break label47;
               }
            } else if ((Boolean)this.rotate.getValue()) {
               if (this.timing.getValue() != AutoTrapTiming.INSTANT) {
                  return;
               }

               flag = true;
               n2 = n;
               break label47;
            }

            n2 = n;
         }

         InteractionHand hand = n2 < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
         if (this.prevSlot == -1 || (Boolean)this.silent.getValue()) {
            this.prevSlot = InventoryUtils.getSelectedHotbarSlot();
         }

         if (hand == InteractionHand.MAIN_HAND) {
            InventoryUtils.setHotbarSlot(n - 36);
         }

         if (flag) {
            float[] floats = RotationUtils.getRotations(hit.getLocation());
            float f = floats[0];
            Globals.mc.player.connection.send(new Rot(f, floats[1], Globals.mc.player.onGround(), Globals.mc.player.horizontalCollision));
            ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
            float f2 = floats[0];
            Globals.mc.player.connection.send(new ServerboundUseItemPacket(hand, 0, f2, floats[1]));
         }

         InteractionHelper.placeBlock(hit, hand, true);
         this.timer2.reset();
         if ((Boolean)this.silent.getValue()) {
            InventoryUtils.setHotbarSlot(this.prevSlot);
            this.prevSlot = -1;
         }
      }
   }

   private void collectBasePositions(BlockPos pos, Set<BlockPos> set, Set<BlockPos> set2) {
      Direction[] directions;
      int n = (directions = Direction.values()).length;

      for (int j = 0; j < n; j++) {
         Direction dir;
         if ((dir = directions[j]).getAxis() != Axis.Y) {
            BlockPos pos2 = pos.offset(dir.getUnitVec3i());
            if (this.canPlaceWithoutPlayer(pos2)) {
               set.add(pos2);
            } else if ((Boolean)this.dynamic.getValue() && set2.add(pos2)) {
               this.collectBasePositions(pos2, set, set2);
            }
         }
      }
   }

   @Override
   public String getMetadata() {
      return this.player != null ? this.player.getName().getString() : "";
   }

   @Subscribe(priority = -3)
   public void onUpdate(EventUpdate event) {
      int n;
      if ((n = InventoryUtils.findItem(Items.OBSIDIAN, true, true)) < 36) {
         if (this.mode.getValue() == AutoTrapMode.MACRO) {
            this.sendNotification(NotificationType.ERROR, "You have no obsidian in your hotbar!");
            this.toggle();
         }

         this.player = null;
      } else if (!(Boolean)this.swap.getValue() && n != InventoryUtils.getSelectedHotbarSlot() + 36 && n != 45) {
         if (this.mode.getValue() == AutoTrapMode.MACRO) {
            this.sendNotification(NotificationType.ERROR, "You are not holding obsidian!");
            this.toggle();
         }

         this.player = null;
      } else {
         this.player = this.findTarget();
         if (this.player != null) {
            this.trapPositions = this.computeTrapPositions(this.player);
            this.blockHitResult = null;
            if (!AutoTotem.INSTANCE.isActive() && !AutoSurround.INSTANCE.isActive() && !AutoEat.INSTANCE.isEating()) {
               if (this.mode.getValue() == AutoTrapMode.ACTIVE) {
                  if (this.isMoving(this.player)) {
                     this.timer.reset();
                  }

                  if (!this.timer.ticksPassed(this.moveDelay.getValue())) {
                     this.trapPositions.clear();
                     return;
                  }
               }

               if (this.mode.getValue() == AutoTrapMode.UNTIL_MOVE && this.isMoving(this.player)) {
                  this.toggle();
               } else {
                  Iterator it = this.trapPositions.iterator();

                  AutoTrap autoTrap;
                  while (true) {
                     if (it.hasNext()) {
                        BlockPos pos;
                        this.blockHitResult = InteractionHelper.getPlaceBlockHit(
                           pos = (BlockPos)it.next(),
                           (Boolean)this.strictDir.getValue(),
                           this.placeRange.getValue().floatValue(),
                           this.wallRange.getValue().floatValue()
                        );
                        if (this.blockHitResult == null) {
                           continue;
                        }

                        autoTrap = this;
                        this.blockPos = pos;
                        break;
                     }

                     autoTrap = this;
                     break;
                  }

                  if (autoTrap.blockHitResult == null) {
                     if ((Boolean)this.returnSetting.getValue() && this.prevSlot != -1) {
                        InventoryUtils.setHotbarSlot(this.prevSlot);
                        this.prevSlot = -1;
                     }

                     if (this.mode.getValue() == AutoTrapMode.MACRO) {
                        this.toggle();
                     }

                     this.blockPos = null;
                  } else {
                     if ((Boolean)this.rotate.getValue()) {
                        RusherHackAPI.getRotationManager().updateRotation(this.blockHitResult, this.speed.getValue());
                     }

                     if (this.timing.getValue() != AutoTrapTiming.SEQUENTIAL) {
                        this.placeBlock(this.blockHitResult, n);
                     }
                  }
               }
            } else {
               this.blockPos = null;
            }
         }
      }
   }

   private Player findTarget() {
      Player player2 = this.ignoreSelf.getValue() ? null : Globals.mc.player;
      double d = this.enemyRange.getValue().floatValue();
      if ((Boolean)this.logoutSpots.getValue()) {
         Iterator it = LogoutSpots.INSTANCE.getSpots().values().iterator();

         label54:
         while (true) {
            Iterator it2 = it;

            while (true) {
               if (!it2.hasNext()) {
                  break label54;
               }

               LogoutSpotEntry logoutSpotEntry = (LogoutSpotEntry)it.next();
               if (!RusherHackAPI.getRelationManager().isFriend(logoutSpotEntry.getPlayer().getName().getString()) || !(Boolean)this.friendProtect.getValue()) {
                  float f;
                  if ((f = RaycastHelper.getDistanceToEntity(logoutSpotEntry.getPlayer())) <= d) {
                     d = f;
                     player2 = logoutSpotEntry.getPlayer();
                  }
                  break;
               }

               it2 = it;
            }
         }
      }

      double d2 = this.enemyRange.getValue().floatValue();
      Iterator it3 = Globals.mc.level.players().iterator();

      label41:
      while (true) {
         Iterator it4 = it3;

         while (it4.hasNext()) {
            Player player3;
            if ((player3 = (Player)it3.next()) instanceof LocalPlayer) {
               it4 = it3;
            } else {
               if (!RusherHackAPI.getRelationManager().isFriend(player3.getName().getString()) || !(Boolean)this.friendProtect.getValue()) {
                  float f2;
                  if ((f2 = RaycastHelper.getDistanceToEntity(player3)) <= d2) {
                     d2 = f2;
                     player2 = player3;
                  }
                  continue label41;
               }

               it4 = it3;
            }
         }

         return player2;
      }
   }

   @Subscribe(stage = Stage.POST)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (this.timing.getValue() == AutoTrapTiming.SEQUENTIAL && this.blockHitResult != null) {
         int n;
         if ((n = InventoryUtils.findItem(Items.OBSIDIAN, true, true)) < 36
            || !(Boolean)this.swap.getValue() && n != InventoryUtils.getSelectedHotbarSlot() + 36 && n != 45) {
            return;
         }

         this.placeBlock(this.blockHitResult, n);
      }
   }
}