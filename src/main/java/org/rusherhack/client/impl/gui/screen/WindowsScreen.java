package org.rusherhack.client.impl.gui.screen;
import org.rusherhack.client.impl.module.client.Windows;

import java.util.Iterator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.graphic.IGraphic;
import org.rusherhack.client.api.render.graphic.VectorGraphic;
import org.rusherhack.client.api.ui.window.WindowHandlerBase;

public final class WindowsScreen extends RusherHackScreen {
   public static IGraphic defaultIconIcon = null;
   public static IGraphic windowsIcon = null;

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void mouseMoved(double d, double d2) {
      super.mouseMoved(d, d2);
      RusherHackClient.rusherHackClient.getThemeManager().getWindowHandler().mouseMoved(d, d2);
   }

   @Override
   public void init() {
      super.init();
   }

   @Override
   public void onClose() {
      super.onClose();

      for (Iterator it = RusherHackClient.rusherHackClient.getWindowManager().getVisibleWindows().iterator(); it.hasNext(); ) {
         ((Window)it.next()).getRootView().unfocus();
      }

      this.mouseReleased(new MouseButtonEvent(0.0, 0.0, new MouseButtonInfo(0, 0)));
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
      double d = mouseButtonEvent.x();
      double d2 = mouseButtonEvent.y();
      int n = mouseButtonEvent.button();
      boolean flag2;
      if (!(flag2 = super.mouseClicked(mouseButtonEvent, flag))) {
         WindowHandlerBase windowHandlerBase = RusherHackClient.rusherHackClient.getThemeManager().getWindowHandler();
         windowHandlerBase.mouseClicked(d, d2, n);
         return flag2;
      }

      for (Iterator it = RusherHackClient.rusherHackClient.getWindowManager().getVisibleWindows().iterator(); it.hasNext(); ) {
         ((Window)it.next()).setFocused(false);
      }

      return flag2;
   }

   @Override
   public boolean charTyped(CharacterEvent characterEvent) {
      int n = characterEvent.codepoint();
      characterEvent.modifiers();
      RusherHackClient.rusherHackClient.getThemeManager().getWindowHandler().charTyped((char)n);
      return super.charTyped(characterEvent);
   }

   @Override
   public void render(GuiGraphics graphics, int n, int n2, float f) {
      super.render(graphics, n, n2, f);
      WindowHandlerBase windowHandlerBase = RusherHackClient.rusherHackClient.getThemeManager().getWindowHandler();
      RenderContext context = new RenderContext(graphics, f);
      windowHandlerBase.render(context, n, n2);
   }

   @Override
   public void tick() {
      RusherHackClient.rusherHackClient.getThemeManager().getWindowHandler().tick();
      super.tick();
   }

   public WindowsScreen() {
      super("Windows");

      try {
         this.setGraphic(windowsIcon = new VectorGraphic("rusherhack/graphics/screens/windows.svg", 128, 128));
         defaultIconIcon = new VectorGraphic("rusherhack/graphics/windows/default_icon.svg", 32, 32);
      } catch (Throwable e) {
         RusherHackClient.logger.error("Failed to load window icons: ", new Object[]{e});
      }
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3, double d4) {
      boolean flag = super.mouseScrolled(d, d2, d3, d4);
      if (RusherHackClient.rusherHackClient.getThemeManager().getWindowHandler().mouseScrolled(d, d2, d4)) {
         return true;
      } else {
         return flag;
      }
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
      double d = mouseButtonEvent.x();
      double d2 = mouseButtonEvent.y();
      int n = mouseButtonEvent.button();
      super.mouseReleased(mouseButtonEvent);
      RusherHackClient.rusherHackClient.getThemeManager().getWindowHandler().mouseReleased(d, d2, n);
      return true;
   }

   @Override
   public boolean keyPressed(KeyEvent keyEvent) {
      int n = keyEvent.key();
      int n2 = keyEvent.scancode();
      int n3 = keyEvent.modifiers();
      if (RusherHackClient.rusherHackClient.getThemeManager().getWindowHandler().keyTyped(n, n2, n3)) {
         return true;
      } else {
         return super.keyPressed(keyEvent);
      }
   }

   @Override
   public float getGuiScale() {
      return RusherHackClient.rusherHackClient.getThemeManager().getWindowHandler().getScale();
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
      return super.mouseDragged(mouseButtonEvent, d, d2);
   }
}
