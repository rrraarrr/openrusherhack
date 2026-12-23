package org.rusherhack.client.impl.util;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.impl.render.ItemSubmitNodeCollector;
import org.rusherhack.core.utils.ColorUtils;

public class AutoSorterChest {
   private static FeatureRenderDispatcher featureRenderDispatcher = null;
   private static final SubmitNodeStorage submitNodeStorage = new SubmitNodeStorage();
   private static final ItemSubmitNodeCollector itemSubmitNodeCollector = new ItemSubmitNodeCollector(AutoSorterChest.submitNodeStorage, false, -1, false);
   private List<ItemStack> itemStackList;
   public final BlockPos blockPos;
   private static boolean hasSubmittedItems = false;

   public void renderItems(PoseStack poseStack) {
      Vec3 vec = Globals.mc.gameRenderer.getMainCamera().position();
      double d = 0.0;
      double d2 = 0.0;
      double d3 = 0.5;
      Iterator it = this.itemStackList.iterator();

      label23:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            ItemStack stack;
            if (!(stack = (ItemStack)it.next()).isEmpty()) {
               double d4 = this.blockPos.getX() + d;
               double d5 = this.blockPos.getY() + 0.8 - d2;
               double d6 = this.blockPos.getZ() + d3;
               submitItemRender(poseStack, stack, d4 - vec.x, d5 - vec.y, d6 - vec.z, 0.25F, this.blockPos.hashCode());
               if ((d += 0.15) >= 1.0) {
                  d = 0.0;
                  if ((d2 += 0.15) >= 1.0) {
                     d2 = 0.0;
                     d3 += 0.15;
                  }
               }
               continue label23;
            }
         }

         return;
      }
   }

   public List<ItemStack> getNonEmptyItems() {
      ArrayList list = new ArrayList();
      Iterator it = this.itemStackList.iterator();

      while (it.hasNext()) {
         ItemStack stack;
         if (!(stack = (ItemStack)it.next()).isEmpty()) {
            list.add(stack);
         }
      }

      return list;
   }

   public boolean containsMatchingItem(Predicate<ItemStack> predicate) {
      Iterator it = this.getNonEmptyItems().iterator();

      while (it.hasNext()) {
         ItemStack stack = (ItemStack)it.next();
         if (predicate.test(stack)) {
            return true;
         }
      }

      return false;
   }

   public int getEmptySlotCount() {
      int n = 0;
      Iterator it = this.itemStackList.iterator();

      while (it.hasNext()) {
         if (((ItemStack)it.next()).isEmpty()) {
            n++;
         }
      }

      return n;
   }

   public boolean isEmpty() {
      return this.getNonEmptyItems().isEmpty();
   }

   public int getOutlineColor() {
      return ColorUtils.transparency(Color.RED.getRGB(), 0.25F);
   }

   public static void flushRenderedItems() {
      if (hasSubmittedItems) {
         getFeatureRenderDispatcher().renderAllFeatures();
         submitNodeStorage.endFrame();
         Globals.mc.renderBuffers().bufferSource().endBatch();
         Globals.mc.renderBuffers().crumblingBufferSource().endBatch();
         Globals.mc.renderBuffers().outlineBufferSource().endOutlineBatch();
         hasSubmittedItems = false;
      }
   }

   private static FeatureRenderDispatcher getFeatureRenderDispatcher() {
      if (featureRenderDispatcher == null) {
         featureRenderDispatcher = new FeatureRenderDispatcher(
            submitNodeStorage,
            Globals.mc.getBlockRenderer(),
            Globals.mc.renderBuffers().bufferSource(),
            Globals.mc.getAtlasManager(),
            Globals.mc.renderBuffers().outlineBufferSource(),
            Globals.mc.renderBuffers().crumblingBufferSource(),
            Globals.mc.font
         );
      }

      return featureRenderDispatcher;
   }

   public void renderBox(IRenderer3D renderer) {
      BlockPos[] positions;
      int n = (positions = this.getBlockPositions()).length;

      for (int i = 0; i < n; ) {
         BlockPos pos = positions[i];
         VoxelShape shape = Globals.mc.level.getBlockState(pos).getShape(Globals.mc.level, pos);
         double x = pos.getX();
         double y = pos.getY();
         double z = pos.getZ();
         i++;
         renderer.drawShape(shape, x, y, z, false, true, this.getOutlineColor());
      }
   }

   public AutoSorterChest(BlockPos pos, List<ItemStack> list) {
      this.blockPos = pos;
      this.itemStackList = list;
   }

   public void setItemStackList(List<ItemStack> list) {
      this.itemStackList = list;
   }

   public List<ItemStack> getItemStackList() {
      return this.itemStackList;
   }

   public boolean containsBlockPos(BlockPos pos) {
      BlockPos[] positions;
      int n = (positions = this.getBlockPositions()).length;

      for (int i = 0; i < n; i++) {
         if (positions[i].equals(pos)) {
            return true;
         }
      }

      return false;
   }

   public BlockPos[] getBlockPositions() {
      BlockEntity blockEntity = Globals.mc.level.getBlockEntity(this.blockPos);
      if (this.blockPos != null && blockEntity != null) {
         if (blockEntity instanceof ChestBlockEntity) {
            BlockState state;
            ChestType chestType = (state = Globals.mc.level.getBlockState(this.blockPos)).hasProperty(ChestBlock.TYPE)
               ? state.getValue(ChestBlock.TYPE)
               : ChestType.SINGLE;
            if (!chestType.equals(ChestType.SINGLE)) {
               Direction dir = ChestBlock.getConnectedDirection(state);
               BlockPos[] positions = new BlockPos[]{this.blockPos, null};
               positions[1] = this.blockPos.relative(dir);
               return positions;
            }
         }

         return new BlockPos[]{this.blockPos};
      } else {
         return new BlockPos[0];
      }
   }

   public static void submitItemRender(PoseStack poseStack, ItemStack stack, double d, double d2, double d3, float f2, int n) {
      if (Globals.mc.level != null && !stack.isEmpty()) {
         ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
         Globals.mc.getItemModelResolver().updateForTopItem(itemStackRenderState, stack, ItemDisplayContext.GROUND, Globals.mc.level, null, n);
         if (!itemStackRenderState.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(d, d2, d3);
            poseStack.scale(f2, f2, f2);
            itemStackRenderState.submit(poseStack, itemSubmitNodeCollector, 15728880, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
            hasSubmittedItems = true;
         }
      }
   }
}
