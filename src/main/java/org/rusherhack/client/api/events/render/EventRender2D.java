package org.rusherhack.client.api.events.render;

import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.core.event.stage.Stage;

public final class EventRender2D extends EventRender {
   private final RenderContext renderContext;
   private final GuiGraphics guiGraphics;

   public RenderContext getRenderContext() {
      return this.renderContext;
   }

   public EventRender2D(GuiGraphics graphics, float f) {
      super(f);
      this.guiGraphics = graphics;
      this.renderContext = new RenderContext(graphics, f);
   }

   public GuiGraphics getGraphics() {
      return this.renderContext.graphics();
   }

   public Matrix3x2fStack getMatrixStack() {
      return this.guiGraphics.pose();
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }
}
