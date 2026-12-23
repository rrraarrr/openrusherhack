package org.rusherhack.client.api.render;

import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix3x2fStack;

public record RenderContext(GuiGraphics guiGraphics, float N) {
   public GuiGraphics graphics() {
      return this.guiGraphics;
   }

   public Matrix3x2fStack pose() {
      return this.guiGraphics.pose();
   }

   public float partialTicks() {
      return this.N;
   }
}
