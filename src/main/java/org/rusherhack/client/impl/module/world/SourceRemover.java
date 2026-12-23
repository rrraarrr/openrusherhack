package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.impl.module.movement.Speed;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.internal.EventBaritoneControl;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.system.IRotationManager;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.Timer;

public final class SourceRemover extends ToggleableModule {
   private HashMap<BlockPos, BlockHitResult> blockPosMap;
   private final ColorSetting colorSetting;
   private final BooleanSetting strictDir = new BooleanSetting("StrictDir", true);
   private final BooleanSetting bubbleColumns = new BooleanSetting("BubbleColumns", true);
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private final EnumSetting<SourceRemoverPriority> priority = new EnumSetting<>("Priority", SourceRemoverPriority.LOWEST);
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 180.0F, 20.0F, 180.0F).incremental(1.0);
   private long lastActionTime;
   private BlockHitResult blockHitResult;
   private final BooleanSetting raytrace = new BooleanSetting("Raytrace", true);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final Timer timer = new Timer();
   private BlockPos blockPos;
   private final BooleanSetting water = new BooleanSetting("Water", true);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 1, 0, 20);
   private final BooleanSetting swap = new BooleanSetting("Swap", true);
   private final BooleanSetting lava = new BooleanSetting("Lava", true);
   private final BooleanSetting pauseBaritone = new BooleanSetting("PauseBaritone", false);
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 4.0F, 1.0F, 6.0F);
   private static final long j = 1000L;

   public SourceRemover() {
      super("SourceRemover", "Fills water and lava sources with blocks", ModuleCategory.WORLD);
      ColorSetting colorSetting2 = new ColorSetting("Color", ColorUtils.transparency(Color.CYAN, 50));
      this.colorSetting = colorSetting2.setThemeSync(true);
      this.lastActionTime = System.currentTimeMillis();
      this.blockPosMap = new HashMap<>();
      this.blockHitResult = null;
      this.blockPos = null;
      this.rotate.addSubSettings(new Setting[]{this.speed});
      this.render.addSubSettings(new Setting[]{this.colorSetting});
      this.water.addSubSettings(new Setting[]{this.bubbleColumns});
      this.registerSettings(this.priority, this.range, this.delay, this.rotate, this.raytrace, this.strictDir, this.swap, this.water, this.lava, this.render);
      if (RusherHackClient.BARITONE_LOADED) {
         this.registerSettings(new Setting[]{this.pauseBaritone});
      }
   }

   private HashMap<BlockPos, BlockHitResult> findSourceBlocks() {
      HashMap map = new HashMap();
      Iterator it = WorldUtils.getSphere(Globals.mc.player.blockPosition(), this.range.getValue()).iterator();

      label52:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            BlockPos pos = (BlockPos)it.next();
            BlockState state = Globals.mc.level.getBlockState(pos);
            FluidState fluidState = Globals.mc.level.getFluidState(pos);
            Block block = state.getBlock();
            if (!fluidState.isSource()) {
               continue label52;
            }

            if (!state.canBeReplaced()) {
               it2 = it;
            } else if (!WorldUtils.checkCollision(pos)) {
               it2 = it;
            } else {
               if (fluidState.is(FluidTags.WATER)) {
                  if (!(Boolean)this.water.getValue()) {
                     it2 = it;
                     continue;
                  }

                  if (!(Boolean)this.bubbleColumns.getValue() && block == Blocks.BUBBLE_COLUMN) {
                     it2 = it;
                     continue;
                  }
               }

               if (fluidState.is(FluidTags.LAVA) && !(Boolean)this.lava.getValue()) {
                  it2 = it;
               } else {
                  BlockHitResult hit;
                  BlockHitResult hit2;
                  if (AirPlace.INSTANCE.isToggled()) {
                     Vec3 vec;
                     Direction dir = Direction.getApproximateNearest(
                           (vec = Globals.mc.player.position().subtract(pos.getX(), pos.getY(), pos.getZ())).x, vec.y, vec.z
                        )
                        .getOpposite();
                     hit2 = hit = new BlockHitResult(RaycastHelper.getHitVec(pos, dir, false), dir, pos, false);
                  } else {
                     hit2 = hit = InteractionHelper.getPlaceBlockHit(pos, (Boolean)this.strictDir.getValue(), (Boolean)this.raytrace.getValue(), this.range.getValue().floatValue());
                  }

                  if (hit2 == null) {
                     it2 = it;
                  } else {
                     map.put(pos, hit);
                     it2 = it;
                  }
               }
            }
         }

         return map;
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue()) {
         IRenderer3D renderer = event.getRenderer();
         renderer.begin(event.getMatrixStack());
         BlockPos pos = this.blockPos;
         Iterator it = this.blockPosMap.keySet().iterator();

         while (it.hasNext()) {
            BlockPos pos2 = (BlockPos)it.next();
            boolean flag = pos2.equals(pos);
            renderer.drawBox(pos2, flag, true, this.colorSetting.getValueRGB());
         }

         renderer.end();
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      this.blockPosMap = this.findSourceBlocks();
      if (this.blockPosMap.isEmpty()) {
         this.blockPos = null;
         this.blockHitResult = null;
      } else {
         if (this.timer.ticksPassed(this.delay.getValue())) {
            BlockPos pos = null;
            BlockHitResult hit = null;
            Iterator it = this.blockPosMap.entrySet().iterator();

            label71:
            while (true) {
               for (Iterator it2 = it; it2.hasNext(); it2 = it) {
                  Entry entry;
                  BlockPos pos2 = (BlockPos)(entry = (Entry)it.next()).getKey();
                  BlockHitResult hit2 = (BlockHitResult)entry.getValue();
                  if (pos != null) {
                     switch ((SourceRemoverPriority)this.priority.getValue()) {
                        case FURTHEST:
                           if (Globals.mc.player.distanceToSqr(pos2.getX(), pos2.getY(), pos2.getZ())
                              > Globals.mc.player.distanceToSqr(pos.getX(), pos.getY(), pos.getZ())) {
                              pos = pos2;
                              hit = hit2;
                           }
                           continue label71;
                        case LOWEST:
                           if (pos2.getY() < pos.getY()) {
                              pos = pos2;
                              hit = hit2;
                           }
                           continue label71;
                        case HIGHEST:
                           if (pos2.getY() > pos.getY()) {
                              pos = pos2;
                              hit = hit2;
                           }
                        default:
                           continue label71;
                     }
                  }

                  pos = pos2;
                  hit = hit2;
               }

               this.blockPos = pos;
               this.blockHitResult = hit;
               break;
            }
         }

         if (this.blockHitResult != null) {
            int n;
            if ((
                  n = InventoryUtils.findItemHotbar(
                     a -> {
                        ItemStack stack = a;
                        Item item;
                        if ((item = stack.getItem()) instanceof BlockItem) {
                           Block block;
                           if ((block = ((BlockItem)item).getBlock()).defaultBlockState().canBeReplaced(Fluids.WATER)) {
                              return false;
                           }

                           if (block instanceof LiquidBlockContainer
                              && ((LiquidBlockContainer)block)
                                 .canPlaceLiquid(Globals.mc.player, Globals.mc.level, BlockPos.ZERO, block.defaultBlockState(), Fluids.WATER)) {
                              return false;
                           }

                           return true;
                        } else {
                           return false;
                        }
                     }
                  )
               )
               != -1) {
               if (RusherHackClient.BARITONE_LOADED && (Boolean)this.pauseBaritone.getValue()) {
                  this.lastActionTime = System.currentTimeMillis();
               }

               if (this.timer.ticksPassed(this.delay.getValue())) {
                  BlockPos pos3 = this.blockHitResult.getBlockPos();
                  Direction dir = this.blockHitResult.getDirection();
                  if ((Boolean)this.rotate.getValue()) {
                     IRotationManager rotationManager;
                     (rotationManager = RusherHackAPI.getRotationManager()).updateRotation(pos3, dir, this.speed.getValue());
                     if (!AirPlace.INSTANCE.isToggled() && !rotationManager.isLookingAt(pos3, dir) && !rotationManager.isLookingAt(pos3.relative(dir), dir.getOpposite())) {
                        return;
                     }
                  }

                  int n2 = InventoryUtils.getSelectedHotbarSlot();
                  if ((Boolean)this.swap.getValue() && !(Globals.mc.player.getMainHandItem().getItem() instanceof BlockItem)) {
                     InventoryUtils.setHotbarSlot(n);
                  }

                  InteractionHelper.placeBlock(this.blockHitResult, InteractionHand.MAIN_HAND, true);
                  InventoryUtils.setHotbarSlot(n2);
                  this.blockHitResult = null;
                  this.blockPos = null;
                  this.timer.reset();
               }
            }
         }
      }
   }

   @Subscribe
   private void onBaritoneControl(EventBaritoneControl event) {
      if (System.currentTimeMillis() - this.lastActionTime <= j) {
         event.setCancelled(true);
      }
   }
}
