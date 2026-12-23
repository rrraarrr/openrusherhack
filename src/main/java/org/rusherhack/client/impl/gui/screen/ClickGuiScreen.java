package org.rusherhack.client.impl.gui.screen;
import org.rusherhack.client.impl.module.client.ClickGUI;

import java.io.IOException;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.accessors.gui.IMixinScreen;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.graphic.IGraphic;
import org.rusherhack.client.api.render.graphic.VectorGraphic;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;
import org.rusherhack.client.api.ui.theme.ITheme;

public final class ClickGuiScreen extends RusherHackScreen {
   public static IGraphic clickguiIcon;
   public static boolean handledKey = false;

   @Override
   public void onClose() {
      this.mouseReleased(new MouseButtonEvent(0.0, 0.0, new MouseButtonInfo(0, 0)));
      ITheme theme = RusherHackClient.rusherHackClient.getThemeManager().getClickGuiTheme();
      RusherHackClient.rusherHackClient.getConfigManager().saveConfig(RusherHackClient.rusherHackClient.getThemeManager().getThemeConfig(theme));
      super.onClose();
   }

   @Override
   public boolean keyPressed(KeyEvent keyEvent) {
      int n = keyEvent.key();
      int n2 = keyEvent.scancode();
      int n3 = keyEvent.modifiers();
      if (RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().keyTyped(n, n2, n3)) {
         handledKey = true;
         return true;
      } else {
         handledKey = false;
         return super.keyPressed(keyEvent);
      }
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
      return super.mouseDragged(mouseButtonEvent, d, d2);
   }

   public ClickGuiScreen() {
      super("ClickGui");

      try {
         this.setGraphic(clickguiIcon = new VectorGraphic("rusherhack/graphics/screens/clickgui.svg", 64, 64));
      } catch (Exception e) {
         RusherHackClient.logger.error("Failed to load ClickGUI icon", new Object[]{e});
      }
   }

   @Override
   public void render(GuiGraphics graphics, int n, int n2, float f) {
      PanelHandlerBase panelHandlerBase = RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler();
      super.render(graphics, n, n2, f);
      panelHandlerBase.render(new RenderContext(graphics, f), n, n2);
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
      double d = mouseButtonEvent.x();
      double d2 = mouseButtonEvent.y();
      int n = mouseButtonEvent.button();
      if (RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().mouseClicked(d, d2, n)) {
         return true;
      } else if (super.mouseClicked(mouseButtonEvent, flag)) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
      double d = mouseButtonEvent.x();
      double d2 = mouseButtonEvent.y();
      int n = mouseButtonEvent.button();
      RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().mouseReleased(d, d2, n);
      super.mouseReleased(mouseButtonEvent);
      return true;
   }

   @Override
   public boolean charTyped(CharacterEvent characterEvent) {
      int n = characterEvent.codepoint();
      characterEvent.modifiers();
      if (RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().charTyped((char)n)) {
         return true;
      } else {
         return super.charTyped(characterEvent);
      }
   }

   @Override
   public void init() {
      PanelHandlerBase panelHandlerBase = RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler();
      if (!((IMixinScreen)(Object)this).isInitialized() && !panelHandlerBase.positionsInitialized) {
         panelHandlerBase.setDefaultPositions();
      }

      super.init();
   }

   @Override
   public void mouseMoved(double d, double d2) {
      RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().mouseMoved(d, d2);
      super.mouseMoved(d, d2);
   }

   @Override
   public float getGuiScale() {
      return RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().getScale();
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3, double d4) {
      if (RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().mouseScrolled(d, d2, d4)) {
         return true;
      } else {
         return super.mouseScrolled(d, d2, d3, d4);
      }
   }

   @Override
   public void tick() {
      super.tick();
      RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().tick();
   }
}
