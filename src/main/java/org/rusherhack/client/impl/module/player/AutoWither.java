package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.util.switchmap.AutoWitherSwitchMap;
import org.rusherhack.client.impl.module.combat.AutoSurround;
import org.rusherhack.client.impl.module.combat.AutoTotem;
import org.rusherhack.client.impl.module.movement.Speed;
import org.rusherhack.client.impl.module.world.AirPlace;

import java.awt.Color;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.WitherSkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.Shapes;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.events.world.EventEntity$Add;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.Pair;
import org.rusherhack.core.utils.Timer;

public final class AutoWither extends ToggleableModule {
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 2, 0, 20);
   private Direction direction;
   private static final BlockPos[] blockPosArray;
   private final ColorSetting colorSetting;
   private BlockPos basePos;
   private static final BlockPos[] blockPosArray2;
   private final Timer timer = new Timer();
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private final BooleanSetting strictDir = new BooleanSetting("StrictDir", true);
   private final BooleanSetting silentSwap = new BooleanSetting("SilentSwap", true);
   private final EnumSetting<AutoWitherMode> mode = new EnumSetting<>("Mode", AutoWitherMode.HORIZONTAL);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private static final BlockPos[] blockPosArray3;
   private static final BlockPos[] blockPosArray4;
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 180.0F, 20.0F, 180.0F).incremental(1.0);

   public AutoWither() {
      super("AutoWither", "Automatically spawn a wither", ModuleCategory.PLAYER);
      ColorSetting colorSetting2 = new ColorSetting("Color", ColorUtils.transparency(Color.CYAN, 50));
      this.colorSetting = colorSetting2.setThemeSync(true);
      this.basePos = null;
      this.direction = null;
      this.render.addSubSettings(new Setting[]{this.colorSetting});
      this.rotate.addSubSettings(new Setting[]{this.speed});
      this.registerSettings(this.mode, this.delay, this.silentSwap, this.strictDir, this.rotate, this.render);
      this.setNotify(false);
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      IRenderer3D renderer = event.getRenderer();
      if ((Boolean)this.render.getValue() && this.basePos != null) {
         renderer.begin(event.getMatrixStack());
         Pair pair = this.findNextPlacement(this.basePos, this.direction);
         BlockPos[] positions;
         AutoWither autoWither;
         if (this.mode.getValue().equals(AutoWitherMode.HORIZONTAL)) {
            positions = blockPosArray3;
            autoWither = this;
         } else {
            positions = blockPosArray2;
            autoWither = this;
         }

         Direction dir = autoWither.direction;
         BlockPos[] positions2;
         int n = (positions2 = this.rotateOffsets(positions, dir)).length;

         for (int i = 0; i < n; ) {
            BlockPos pos = positions2[i];
            BlockPos pos2 = this.basePos.offset(pos);
            i++;
            renderer.drawBox(pos2, true, false, this.colorSetting.getValueRGB());
         }

         if (this.mode.getValue().equals(AutoWitherMode.HORIZONTAL)) {
            positions = blockPosArray4;
            autoWither = this;
         } else {
            positions = blockPosArray;
            autoWither = this;
         }

         Direction dir2 = autoWither.direction;
         BlockPos[] positions3;
         int n2 = (positions3 = this.rotateOffsets(positions, dir2)).length;

         for (int j = 0; j < n2; ) {
            BlockPos pos3 = positions3[j];
            BlockPos pos4 = this.basePos.offset(pos3);
            j++;
            renderer.drawBox(pos4, true, false, this.colorSetting.getValueRGB());
         }

         if (pair != null) {
            Vec3 vec;
            BlockHitResult hit;
            Vec3 vec2 = vec = (hit = (BlockHitResult)pair.getA()).getLocation();
            BlockPos pos5 = hit.getBlockPos();
            renderer.drawBox(pos5, false, true, this.colorSetting.getValueRGB());
            double d = vec2.x - 0.1;
            double d2 = vec.y - 0.1;
            double d3 = vec.z - 0.1;
            renderer.drawBox(d, d2, d3, 0.2, 0.2, 0.2, true, false, this.colorSetting.getValueRGB());
         }

         renderer.end();
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (!AutoTotem.INSTANCE.isActive() && !AutoSurround.INSTANCE.isActive() && !AutoEat.INSTANCE.isEating()) {
         if (this.basePos == null) {
            HitResult hit = Globals.mc.hitResult;
            BlockHitResult hit2;
            if (!(Globals.mc.hitResult instanceof BlockHitResult)
               || (hit2 = (BlockHitResult)hit).getType() == Type.MISS
               || hit2.getDirection() == Direction.DOWN) {
               RusherHackAPI.getNotificationManager().send(NotificationType.ERROR, "You are not looking at the top of a block");
               this.toggle();
               return;
            }
         }

         Predicate<ItemStack> predicate = a2 -> {
ItemStack stack = a2;
            Item item;
            if ((item = stack.getItem()) instanceof BlockItem && ((BlockItem)item).getBlock() instanceof WitherSkullBlock) {
               return true;
            } else {
               return false;
            }
         };
         int n = InventoryUtils.getItemCount(predicate, true, true);
         predicate = a3 -> {
            ItemStack stack2 = a3;
            BlockItem blockItem2;
            Item item2;
            if (!((item2 = stack2.getItem()) instanceof BlockItem)
               || !(blockItem2 = (BlockItem)item2).getBlock().equals(Blocks.SOUL_SAND) && !blockItem2.getBlock().equals(Blocks.SOUL_SOIL)) {
               return false;
            }

            return true;
         };
         int n2 = InventoryUtils.getItemCount(predicate, true, true);
         if (n >= 3 && n2 >= 4) {
            label88: {
               if (this.basePos == null) {
                  if (Globals.mc.hitResult == null) {
                     break label88;
                  }

                  HitResult hit3 = Globals.mc.hitResult;
                  BlockHitResult hit4;
                  if (!(Globals.mc.hitResult instanceof BlockHitResult) || !(hit4 = (BlockHitResult)hit3).getType().equals(Type.BLOCK)) {
                     break label88;
                  }

                  this.basePos = hit4.getBlockPos();
                  this.direction = Globals.mc.player.getDirection();
               }

               Pair pair;
               if ((pair = this.findNextPlacement(this.basePos, this.direction)) == null) {
                  return;
               }

               BlockHitResult hit5 = (BlockHitResult)pair.getA();
               if ((Boolean)this.rotate.getValue()) {
                  RusherHackAPI.getRotationManager().updateRotation(hit5, this.speed.getValue());
                  if (!AirPlace.INSTANCE.isToggled() && !RusherHackAPI.getRotationManager().isLookingAt(hit5)) {
                     return;
                  }
               }

               if (!this.timer.ticksPassed(this.delay.getValue())) {
                  return;
               }

               int n3 = InventoryUtils.getSelectedHotbarSlot();
               predicate = a -> {
                  ItemStack stack3 = a;
                  Pair pair2 = pair;
                  Item item3;
                  if ((item3 = stack3.getItem()) instanceof BlockItem) {
                     BlockItem blockItem = (BlockItem)item3;
                     if ((Boolean)pair2.getB()) {
                        return blockItem.getBlock() instanceof WitherSkullBlock;
                     }

                     if (!blockItem.getBlock().equals(Blocks.SOUL_SAND) && !blockItem.getBlock().equals(Blocks.SOUL_SOIL)) {
                        return false;
                     }

                     return true;
                  } else {
                     return false;
                  }
               };
               int n4;
               if ((n4 = InventoryUtils.findItem(predicate, true, true)) < 36) {
                  return;
               }

               this.timer.reset();
               InteractionHand hand = n4 < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
               if (hand == InteractionHand.MAIN_HAND) {
                  InventoryUtils.setHotbarSlot(n4 - 36);
               }

               InteractionHelper.placeBlock(hit5, hand, true);
               if (hand == InteractionHand.MAIN_HAND && (Boolean)this.silentSwap.getValue()) {
                  InventoryUtils.setHotbarSlot(n3);
               }

               return;
            }

            RusherHackAPI.getNotificationManager().send(NotificationType.ERROR, "Please look at a block to place on");
            this.toggle();
         } else {
            RusherHackAPI.getNotificationManager().send(NotificationType.ERROR, "You do not have enough wither skulls or soul sand in your hotbar");
            this.toggle();
         }
      }
   }

   @Subscribe
   private void onEntityAdd(EventEntity$Add add) {
      if (add.getEntity() instanceof WitherBoss) {
         this.toggle();
      }
   }

   static {
      BlockPos[] positions = new BlockPos[4];
      positions[0] = new BlockPos(0, 1, 0);
      positions[1] = new BlockPos(-1, 2, 0);
      positions[2] = new BlockPos(0, 2, 0);
      positions[3] = new BlockPos(1, 2, 0);
      blockPosArray2 = positions;
      positions = new BlockPos[]{new BlockPos(-1, 3, 0), null, null};
      positions[1] = new BlockPos(0, 3, 0);
      positions[2] = new BlockPos(1, 3, 0);
      blockPosArray = positions;
      positions = new BlockPos[]{new BlockPos(-2, 2, 0), null, null, null};
      positions[1] = new BlockPos(-1, 1, 0);
      positions[2] = new BlockPos(-1, 2, 0);
      positions[3] = new BlockPos(-1, 3, 0);
      blockPosArray3 = positions;
      positions = new BlockPos[3];
      positions[0] = new BlockPos(0, 1, 0);
      positions[1] = new BlockPos(0, 2, 0);
      positions[2] = new BlockPos(0, 3, 0);
      blockPosArray4 = positions;
   }

   @Override
   public void onEnable() {
      this.basePos = null;
      this.direction = null;
   }

   private BlockPos[] rotateOffsets(BlockPos[] positions, Direction dir) {
      BlockPos[] positions2 = new BlockPos[positions.length];

      for (int i = 0; i < positions.length; ) {
         BlockPos pos = positions[i];

         int n = i;
         BlockPos pos2 = pos.rotate(switch (AutoWitherSwitchMap.ints[dir.ordinal()]) {
            case 1 -> Rotation.CLOCKWISE_180;
            case 2 -> Rotation.COUNTERCLOCKWISE_90;
            case 3 -> Rotation.CLOCKWISE_90;
            default -> Rotation.NONE;
         });
         i++;
         positions2[n] = pos2;
      }

      return positions2;
   }

   private BlockHitResult findPlacementHit(BlockPos pos, boolean flag) {
      if (WorldUtils.isReplaceble(pos) && WorldUtils.checkCollision(pos, Shapes.block(), null)) {
         if (!flag) {
            if (AirPlace.INSTANCE.isToggled()) {
               Vec3 vec;
               Direction dir = Direction.getApproximateNearest(
                     (vec = Globals.mc.player.position().subtract(pos.getX(), pos.getY(), pos.getZ())).x, vec.y, vec.z
                  )
                  .getOpposite();
               return new BlockHitResult(RaycastHelper.getHitVec(pos, dir, false), dir, pos, false);
            } else {
               return InteractionHelper.getPlaceBlockHit(pos, (Boolean)this.strictDir.getValue(), (Boolean)this.strictDir.getValue(), PlayerUtils.getBlockReach());
            }
         } else {
            Vec3 vec2 = Globals.mc.player.getEyePosition();
            BlockHitResult hit = null;
            double d = PlayerUtils.getBlockReach();
            Direction[] directions;
            int n = (directions = Direction.values()).length;

            for (int i = 0; i < n; i++) {
               Direction dir2 = directions[i];
               BlockPos pos2 = pos.relative(dir2);
               if (Globals.mc.level.getWorldBorder().isWithinBounds(pos2)) {
                  Vec3 vec3 = RaycastHelper.getHitVec(pos2, dir2.getOpposite(), (Boolean)this.strictDir.getValue());
                  double d2;
                  BlockState state;
                  if (!((d2 = vec2.distanceTo(vec3)) > d)
                     && (!(Boolean)this.strictDir.getValue() || RaycastHelper.isFaceVisible(pos2, dir2.getOpposite()))
                     && ((state = Globals.mc.level.getBlockState(pos2)).is(Blocks.SOUL_SAND) || state.is(Blocks.SOUL_SOIL))) {
                     hit = new BlockHitResult(vec3, dir2.getOpposite(), pos2, false);
                     d = d2;
                  }
               }
            }

            return hit;
         }
      } else {
         return null;
      }
   }

   @Nullable
   private Pair<BlockHitResult, Boolean> findNextPlacement(BlockPos pos, Direction dir) {
      BlockPos[] positions;
      Direction dir2;
      if (this.mode.getValue().equals(AutoWitherMode.HORIZONTAL)) {
         positions = blockPosArray3;
         dir2 = dir;
      } else {
         positions = blockPosArray2;
         dir2 = dir;
      }

      Direction dir3 = dir2;
      BlockPos[] positions2;
      int n = (positions2 = this.rotateOffsets(positions, dir3)).length;

      for (int i = 0; i < n; i++) {
         BlockPos pos2 = positions2[i];
         BlockPos pos3 = pos.offset(pos2);
         BlockHitResult hit;
         if ((hit = this.findPlacementHit(pos3, false)) != null) {
            return new Pair<>(hit, false);
         }
      }

      if (this.mode.getValue().equals(AutoWitherMode.HORIZONTAL)) {
         positions = blockPosArray4;
         dir2 = dir;
      } else {
         positions = blockPosArray;
         dir2 = dir;
      }

      Direction dir4 = dir2;
      BlockPos[] positions3 = this.rotateOffsets(positions, dir4);
      int n2 = positions3.length;

      for (int j = 0; j < n2; j++) {
         BlockPos pos4 = positions3[j];
         BlockPos pos5 = pos.offset(pos4);
         BlockHitResult hit2;
         if ((hit2 = this.findPlacementHit(pos5, true)) != null) {
            return new Pair<>(hit2, true);
         }
      }

      return null;
   }
}
