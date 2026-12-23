package org.rusherhack.client.impl.events.game.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import org.rusherhack.core.event.type.Event;

public final class EventRenderArm extends Event {
   private final HumanoidArm humanoidArm;
   private final boolean equipped;
   private final PoseStack poseStack;

   public boolean isEquipped() {
      return this.equipped;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public HumanoidArm getHumanoidArm() {
      return this.humanoidArm;
   }

   public EventRenderArm(PoseStack poseStack2, HumanoidArm humanoidArm2, boolean flag) {
      this.poseStack = poseStack2;
      this.humanoidArm = humanoidArm2;
      this.equipped = flag;
   }
}
