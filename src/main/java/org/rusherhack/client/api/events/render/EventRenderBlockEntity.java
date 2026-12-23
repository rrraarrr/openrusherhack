package org.rusherhack.client.api.events.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderBlockEntity extends EventCancellable {
   private final boolean worldRender;
   private final float partialTicks;
   private SubmitNodeCollector submitNodeCollector;
   private final int packedLight;
   private final BlockEntityRenderState blockEntityRenderState;
   private final PoseStack poseStack;
   private final BlockEntity blockEntity;

   public int getPackedLight() {
      return this.packedLight;
   }

   public boolean isWorldRender() {
      return this.worldRender;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public void setNodeCollector(SubmitNodeCollector submitNodeCollector2) {
      this.submitNodeCollector = submitNodeCollector2;
   }

   public BlockEntityRenderState getRenderState() {
      return this.blockEntityRenderState;
   }

   public BlockEntity getBlockEntity() {
      return this.blockEntity;
   }

   public SubmitNodeCollector getNodeCollector() {
      return this.submitNodeCollector;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }

   public EventRenderBlockEntity(BlockEntity blockEntity2, BlockEntityRenderState blockEntityRenderState2, float f, PoseStack poseStack2, SubmitNodeCollector submitNodeCollector2, int n, boolean flag) {
      this.blockEntity = blockEntity2;
      this.blockEntityRenderState = blockEntityRenderState2;
      this.partialTicks = f;
      this.poseStack = poseStack2;
      this.submitNodeCollector = submitNodeCollector2;
      this.packedLight = n;
      this.worldRender = flag;
   }
}
