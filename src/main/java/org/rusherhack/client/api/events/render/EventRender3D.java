package org.rusherhack.client.api.events.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.level.Level;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.IRenderer3D;

public final class EventRender3D extends EventRender {
   private final IRenderer3D renderer;
   private final PoseStack poseStack;

   public EventRender3D(IRenderer3D renderer2, PoseStack poseStack2, float f) {
      super(f);
      this.renderer = renderer2;
      this.poseStack = poseStack2;
   }

   public IRenderer3D getRenderer() {
      return this.renderer;
   }

   public Level getLevel() {
      return Globals.mc.level;
   }

   public PoseStack getMatrixStack() {
      return this.poseStack;
   }
}
