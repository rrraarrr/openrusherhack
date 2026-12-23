package org.rusherhack.client.impl.events.game.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderFirstPerson extends EventCancellable {
   private final float partialTicks;
   private final PoseStack poseStack;
   private SubmitNodeCollector submitNodeCollector;

   public void setSubmitNodeCollector(SubmitNodeCollector submitNodeCollector2) {
      this.submitNodeCollector = submitNodeCollector2;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.PRE;
   }

   public SubmitNodeCollector getSubmitNodeCollector() {
      return this.submitNodeCollector;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }

   public EventRenderFirstPerson(PoseStack poseStack2, float f, SubmitNodeCollector submitNodeCollector2) {
      this.poseStack = poseStack2;
      this.partialTicks = f;
      this.submitNodeCollector = submitNodeCollector2;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }
}
