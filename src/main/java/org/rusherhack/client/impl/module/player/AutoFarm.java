package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.module.world.FastBreak;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.PumpkinBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.ContainerUtils;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.Timer;

public final class AutoFarm extends ToggleableModule {
   private final BooleanSetting replant = new BooleanSetting("Replant", true);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 3.0F, 1.0F, 6.0F);
   private final BooleanSetting silentSwap = new BooleanSetting("SilentSwap", true);
   private final Map<BlockPos, Block> blockPosMap;
   private final ColorSetting colorSetting;
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 0, 0, 20);
   private BlockPos blockPos;
   private Block targetBlock;
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private final Timer timer = new Timer();

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue() && !this.blockPosMap.isEmpty()) {
         event.getMatrixStack().pushPose();
         event.getRenderer().begin(event.getMatrixStack());
         event.getRenderer().setLineWidth(2.0F);
         Iterator it = this.blockPosMap.entrySet().iterator();

         label41:
         while (true) {
            Iterator it2 = it;

            while (it2.hasNext()) {
               Entry entry;
               BlockPos pos = (BlockPos)(entry = (Entry)it.next()).getKey();
               Block block = (Block)entry.getValue();
               if (RotationHelper.distanceToPlayer(pos) > this.range.getValue() * 2.0F) {
                  it2 = it;
               } else {
                  boolean flag;
                  if (flag = Globals.mc.level.isEmptyBlock(pos)) {
                     if (!(Boolean)this.replant.getValue()) {
                        continue label41;
                     }

                     if (!(block instanceof CropBlock)) {
                        it2 = it;
                        continue;
                     }
                  }

                  VoxelShape shape = flag ? Shapes.block() : Globals.mc.level.getBlockState(pos).getShape(Globals.mc.level, pos);
                  int n = ColorUtils.transparency(flag ? Color.GREEN : Color.RED, 50).getRGB();
                  it2 = it;
                  IRenderer3D renderer = event.getRenderer();
                  double x = pos.getX();
                  double y = pos.getY();
                  double z = pos.getZ();
                  renderer.drawShape(shape, x, y, z, true, true, n);
               }
            }

            event.getRenderer().end();
            event.getMatrixStack().popPose();
            return;
         }
      }
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.blockPos = null;
      this.targetBlock = null;
      this.blockPosMap.clear();
   }

   private void tryBonemeal() {
      Predicate<ItemStack> predicate = a -> a.is(Items.BONE_MEAL);
      if (InventoryUtils.findItem(predicate, true, true) >= 36) {
         Iterator it = WorldUtils.getSphere(PlayerUtils.getEyeBlockPos(), this.range.getValue(), a2 -> {
            if (!Globals.mc.level.isEmptyBlock(a2) && RaycastHelper.getDistanceToBlock(a2) <= this.range.getValue()) {
               return true;
            } else {
               return false;
            }
         }).iterator();

         label24:
         while (true) {
            for (Iterator it2 = it; it2.hasNext(); it2 = it) {
               BlockPos pos = (BlockPos)it.next();
               BlockState state;
               Block block;
               if (!((block = (state = Globals.mc.level.getBlockState(pos)).getBlock()) instanceof BonemealableBlock)
                  || ((BonemealableBlock)block).isValidBonemealTarget(Globals.mc.level, pos, state)) {
                  continue label24;
               }
            }

            return;
         }
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.timer.ticksPassed(this.delay.getValue()) || this.blockPos == null) {
         if (!this.tryReplant()) {
            if (!this.tryHarvest()) {
               this.tryBonemeal();
            }
         }
      }
   }

   public AutoFarm() {
      super("AutoFarm", "Farms animals and crops around you", ModuleCategory.PLAYER);
      ColorSetting colorSetting2 = new ColorSetting("Color", ColorUtils.transparency(Color.CYAN, 50));
      this.colorSetting = colorSetting2.setThemeSync(true);
      this.blockPosMap = new HashMap<>();
      this.render.addSubSettings(new Setting[]{this.colorSetting});
      this.registerSettings(this.replant, this.render, this.delay, this.silentSwap, this.range, this.rotate);
   }

   private int swapToSlot(int n, boolean flag) {
      int n2 = -1;
      if (InventoryMenu.isHotbarSlot(n)) {
         InventoryUtils.setHotbarSlot(n % 9);
         return n2;
      }

      int n3 = n;
      if (Globals.mc.player.hasContainerOpen()) {
         n3 -= 9;
         n3 += ContainerUtils.getMenuSize(Globals.mc.player.containerMenu);
      }

      int n4;
      if ((n4 = InventoryUtils.findItemHotbar(Items.AIR)) == -1 || flag) {
         n4 = InventoryUtils.getSelectedHotbarSlot();
         n2 = n;
      }

      InventoryUtils.swapSlots(n3, n4);
      InventoryUtils.setHotbarSlot(n4);
      return n2;
   }

   private boolean tryHarvest() {
      if (this.blockPos == null || Globals.mc.level.isEmptyBlock(this.blockPos) || RaycastHelper.getDistanceToBlock(this.blockPos) > this.range.getValue()) {
         if (this.blockPos != null) {
            this.timer.reset();
         }

         this.targetBlock = null;
         this.blockPos = null;
      }

      AutoFarm autoFarm;
      label89: {
         if (this.blockPos == null) {
            for (BlockPos pos : WorldUtils.getSphere(PlayerUtils.getEyeBlockPos(), this.range.getValue(), a -> {
               if (!Globals.mc.level.isEmptyBlock(a) && RaycastHelper.getDistanceToBlock(a) <= this.range.getValue()) {
                  return true;
               } else {
                  return false;
               }
            })) {
               BlockState state;
               Block block;
               if (!((block = (state = Globals.mc.level.getBlockState(pos)).getBlock()) instanceof SugarCaneBlock)
                  && !(block instanceof BambooStalkBlock)
                  && !(block instanceof CactusBlock)) {
                  if (block instanceof CropBlock && ((CropBlock)block).isMaxAge(state) || block instanceof PumpkinBlock || state.is(Blocks.MELON)) {
                     autoFarm = this;
                     this.blockPos = pos;
                     this.targetBlock = block;
                     break label89;
                  }
               } else {
                  if (Globals.mc.level.getBlockState(pos.below(1)).is(block) && !Globals.mc.level.getBlockState(pos.below(2)).is(block)) {
                     autoFarm = this;
                     this.blockPos = pos;
                     this.targetBlock = block;
                     break label89;
                  }
               }
            }
         }

         autoFarm = this;
      }

      if (autoFarm.blockPos == null) {
         return false;
      }

      if (FastBreak.INSTANCE.isMiningPos(this.blockPos)) {
         return true;
      }

      if ((Boolean)this.rotate.getValue()) {
         RusherHackAPI.getRotationManager().updateRotation(this.blockPos);
      }

      BlockHitResult hit;
      if ((hit = RusherHackAPI.getRotationManager().getLookRaycast(this.blockPos)).getType() == Type.MISS) {
         if ((Boolean)this.rotate.getValue()) {
            return true;
         }

         Direction dir = Globals.mc.player.getDirection().getOpposite();
         hit = new BlockHitResult(RaycastHelper.getFaceCenter(this.blockPos, dir), dir, this.blockPos, false);
      }

      Globals.mc.gameMode.continueDestroyBlock(this.blockPos, hit.getDirection());
      Globals.mc.player.swing(InteractionHand.MAIN_HAND);
      this.blockPosMap.put(this.blockPos, this.targetBlock);
      return true;
   }

   @Override
   public void onEnable() {
      this.blockPos = null;
      this.targetBlock = null;
      this.blockPosMap.clear();
   }

   private boolean tryReplant() {
      if ((Boolean)this.replant.getValue() && !this.blockPosMap.isEmpty()) {
         BlockHitResult hit = null;
         int n = -1;
         Iterator it = this.blockPosMap.entrySet().iterator();

         BlockHitResult hit2;
         label61:
         while (true) {
            Iterator it2 = it;

            while (it2.hasNext()) {
               Entry entry;
               BlockPos pos = ((BlockPos)(entry = (Entry)it.next()).getKey()).below();
               Block block;
               if (!((block = (Block)entry.getValue()) instanceof CropBlock)) {
                  continue label61;
               }

               CropBlock cropBlock = (CropBlock)block;
               if (RaycastHelper.getDistanceToBlock(pos) > this.range.getValue()) {
                  it2 = it;
               } else {
                  Predicate<ItemStack> predicate = a -> {
ItemStack stack = a;
                     return ItemStack.isSameItem(stack, cropBlock.getCloneItemStack(null, null, null, false));
                  };
                  int n2;
                  if ((n2 = InventoryUtils.findItem(predicate, true, true)) != -1) {
                     BlockHitResult hit3;
                     if ((hit3 = InteractionHelper.getPlaceBlockHit(pos, true, true, this.range.getValue().floatValue())) == null || hit3.getType() == Type.MISS) {
                        continue label61;
                     }

                     hit = hit3;
                     n = n2;
                     hit2 = hit;
                     break label61;
                  }

                  it2 = it;
               }
            }

            hit2 = hit;
            break;
         }

         if (hit2 == null) {
            return false;
         }

         if ((Boolean)this.rotate.getValue()) {
            RusherHackAPI.getRotationManager().updateRotation(hit, 180.0F);
            if (!RusherHackAPI.getRotationManager().isLookingAt(hit)) {
               return true;
            }
         }

         int n3 = -1;
         int n4 = -1;
         InteractionHand hand = n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
         if (hand == InteractionHand.MAIN_HAND) {
            n3 = InventoryUtils.getSelectedHotbarSlot();
            n4 = this.swapToSlot(n, false);
         }

         InteractionHelper.placeBlock(hit, hand, true);
         if (n3 != -1) {
            if (n4 != -1) {
               this.swapToSlot(n4, true);
            }

            InventoryUtils.setHotbarSlot(n3);
         }

         this.timer.reset();
         return true;
      } else {
         return false;
      }
   }
}
