package org.rusherhack.client.impl.gui.screen;
import org.rusherhack.client.impl.gui.panel.ClassicTheme;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.impl.render.BlurRenderer;

public abstract class OverlayScreenBase extends Screen {
   private final Screen screen;

   @Override
   public void tick() {
      if (this.screen != null) {
         this.screen.tick();
      }

      super.tick();
   }

   @Override
   public void onClose() {
      Globals.mc.setScreen(this.screen);
   }

   @Override
   public void render(GuiGraphics graphics, int n, int n2, float f) {
      if (this.screen != null) {
         this.screen.render(graphics, -1, -1, f);
      }

      graphics.pose().translate(0.0F, 0.0F);
      this.renderBackground(graphics, n, n2, f);
   }

   @Override
   public boolean isPauseScreen() {
      return this.screen != null ? this.screen.isPauseScreen() : false;
   }

   @Override
   public void renderBackground(GuiGraphics graphics, int n, int n2, float f) {
      if ((Boolean)ClassicTheme.blur.getValue() && (Boolean)ClassicTheme.screen.getValue()) {
         BlurRenderer.INSTANCE.begin();
         BlurRenderer.INSTANCE.addRect(0.0F, 0.0F, Globals.mc.getWindow().getGuiScaledWidth(), Globals.mc.getWindow().getGuiScaledHeight());
         BlurRenderer.INSTANCE.end();
         BlurRenderer.INSTANCE.applyBlur(ClassicTheme.strength.getValue());
      } else {
         graphics.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
      }
   }

   public OverlayScreenBase(Component component, Screen screen2) {
      super(component);
      this.screen = screen2;
   }

   @Override
   public void resize(int n, int n2) {
      if (this.screen != null) {
         this.screen.resize(super.width, super.height);
      }

      super.resize(n, n2);
   }
}
