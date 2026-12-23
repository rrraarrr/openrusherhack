package org.rusherhack.client.api.events.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderEntity$Nametag extends EventCancellable {
   private Component component;
   private final SubmitNodeCollector submitNodeCollector;
   private final int packedLight;
   private final Entity entity;
   private final PoseStack poseStack;

   public Component getDisplayName() {
      return this.component;
   }

   public EventRenderEntity$Nametag(Entity entity2, Component component2, PoseStack poseStack2, SubmitNodeCollector submitNodeCollector, int n) {
      this.entity = entity2;
      this.component = component2;
      this.poseStack = poseStack2;
      this.submitNodeCollector = submitNodeCollector;
      this.packedLight = n;
   }

   public SubmitNodeCollector getNodeCollector() {
      return this.submitNodeCollector;
   }

   public void setDisplayName(Component component2) {
      this.component = component2;
   }

   public PoseStack getMatrixStack() {
      return this.poseStack;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public int getPackedLight() {
      return this.packedLight;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }
}
