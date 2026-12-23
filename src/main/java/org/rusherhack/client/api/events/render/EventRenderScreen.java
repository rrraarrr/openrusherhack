package org.rusherhack.client.api.events.render;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.joml.Matrix3x2fStack;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.type.EventCancellable;

public final class EventRenderScreen extends EventCancellable {
   private final Screen screen;
   private int mouseX;
   private final GuiGraphics guiGraphics;
   private int mouseY;
   private final float partialTick;

   public int getMouseX() {
      return this.mouseX;
   }

   public Screen getScreen() {
      return this.screen;
   }

   public int getMouseY() {
      return this.mouseY;
   }

   @Override
   public Stage getPreferredStage() {
      return Stage.POST;
   }

   public void setMouseX(int n) {
      this.mouseX = n;
   }

   public GuiGraphics getGraphics() {
      return this.guiGraphics;
   }

   public Matrix3x2fStack getMatrixStack() {
      return this.guiGraphics.pose();
   }

   public void setMouseY(int n) {
      this.mouseY = n;
   }

   public EventRenderScreen(Screen screen2, GuiGraphics graphics, int n, int n2, float f) {
      this.screen = screen2;
      this.guiGraphics = graphics;
      this.mouseX = n;
      this.mouseY = n2;
      this.partialTick = f;
   }

   public float getPartialTick() {
      return this.partialTick;
   }

   @Override
   public Stage getStage() {
      return super.getStage();
   }
}
