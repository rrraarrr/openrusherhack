package org.rusherhack.client.api.events.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderEntity extends EventCancellable {
   private final double x;
   private final float rotationYaw;
   private final PoseStack poseStack;
   private final float partialTicks;
   private final Entity entity;
   private final double z;
   private final double y;
   private final EntityRenderState entityRenderState;
   private SubmitNodeCollector submitNodeCollector;
   private final int packedLight;
   private boolean renderNametag = true;

   public float getRotationYaw() {
      return this.rotationYaw;
   }

   public double getZ() {
      return this.z;
   }

   public double getX() {
      return this.x;
   }

   public PoseStack getMatrixStack() {
      return this.poseStack;
   }

   public double getY() {
      return this.y;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }

   public void setNodeCollector(SubmitNodeCollector submitNodeCollector2) {
      this.submitNodeCollector = submitNodeCollector2;
   }

   public int getPackedLight() {
      return this.packedLight;
   }

   public EntityRenderState getRenderState() {
      return this.entityRenderState;
   }

   public void setRenderModel(boolean flag) {
      this.renderNametag = flag;
   }

   public EventRenderEntity(
      Entity entity2,
      EntityRenderState entityRenderState2,
      double d,
      double d2,
      double d3,
      float f,
      float f2,
      PoseStack poseStack2,
      SubmitNodeCollector submitNodeCollector2,
      int n
   ) {
      this.entity = entity2;
      this.entityRenderState = entityRenderState2;
      this.x = d;
      this.y = d2;
      this.z = d3;
      this.rotationYaw = f;
      this.partialTicks = f2;
      this.poseStack = poseStack2;
      this.submitNodeCollector = submitNodeCollector2;
      this.packedLight = n;
   }

   public SubmitNodeCollector getNodeCollector() {
      return this.submitNodeCollector;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }

   public boolean shouldRenderModel() {
      return this.renderNametag;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }
}
