package org.rusherhack.client.impl.gui.screen;
import org.rusherhack.client.impl.manager.HudManager;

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

public final class HudEditorScreen extends RusherHackScreen {
   private final HudManager hudManager;
   public static IGraphic hudeditorIcon;

   @Override
   public boolean keyPressed(KeyEvent keyEvent) {
      int n = keyEvent.key();
      int n2 = keyEvent.scancode();
      int n3 = keyEvent.modifiers();
      if (RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().keyTyped(n, n2, n3)) {
         return true;
      } else {
         return super.keyPressed(keyEvent);
      }
   }

   @Override
   public void onClose() {
      this.mouseReleased(new MouseButtonEvent(0.0, 0.0, new MouseButtonInfo(0, 0)));
      ITheme theme = RusherHackClient.rusherHackClient.getThemeManager().getHudTheme();
      RusherHackClient.rusherHackClient.getConfigManager().saveConfig(RusherHackClient.rusherHackClient.getThemeManager().getThemeConfig(theme));
      RusherHackClient.rusherHackClient.getConfigManager().saveConfig(RusherHackClient.rusherHackClient.getHudManager().getJsonConfiguration());
      super.onClose();
   }

   @Override
   public boolean charTyped(CharacterEvent characterEvent) {
      int n = characterEvent.codepoint();
      characterEvent.modifiers();
      if (RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().charTyped((char)n)) {
         return true;
      } else {
         return super.charTyped(characterEvent);
      }
   }

   @Override
   public void render(GuiGraphics graphics, int n, int n2, float f) {
      super.render(graphics, n, n2, f);
      RenderContext context = new RenderContext(graphics, f);
      RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().render(context, n, n2);
      RusherHackClient.rusherHackClient.getThemeManager().getHudEditorDock().render(context, n, n2);
   }

   public HudEditorScreen() {
      super("Hud Editor");

      HudEditorScreen hudEditorScreen;
      label13: {
         try {
            this.setGraphic(hudeditorIcon = new VectorGraphic("rusherhack/graphics/screens/hudeditor.svg", 64, 64));
         } catch (Throwable e) {
            if (e instanceof IOException e2) {
               RusherHackClient.logger.error("Failed to load HudEditor icon", new Object[]{e2});
               hudEditorScreen = this;
               break label13;
            }
            throw e;
         }

         hudEditorScreen = this;
      }

      this.hudManager = RusherHackClient.rusherHackClient.getHudManager();
   }

   @Override
   public void renderDock(GuiGraphics graphics, int n, int n2, float f) {
   }

   @Override
   public float getGuiScale() {
      return RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().getHudManagerPanel().getScale();
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
      double d = mouseButtonEvent.x();
      double d2 = mouseButtonEvent.y();
      int n = mouseButtonEvent.button();
      RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().mouseReleased(d, d2, n);
      super.mouseReleased(mouseButtonEvent);
      return true;
   }

   @Override
   public void init() {
      PanelHandlerBase panelHandlerBase = RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().getHudManagerPanel();
      if (!((IMixinScreen)(Object)this).isInitialized() && panelHandlerBase != null && !panelHandlerBase.positionsInitialized) {
         panelHandlerBase.setDefaultPositions();
      }

      super.init();
   }

   @Override
   public boolean keyReleased(KeyEvent keyEvent) {
      return super.keyReleased(keyEvent);
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3, double d4) {
      if (RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().mouseScrolled(d, d2, d4)) {
         return true;
      } else {
         return super.mouseScrolled(d, d2, d3, d4);
      }
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
      double d = mouseButtonEvent.x();
      double d2 = mouseButtonEvent.y();
      int n = mouseButtonEvent.button();
      if (super.mouseClicked(mouseButtonEvent, flag)) {
         return true;
      } else if (RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().mouseClicked(d, d2, n)) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void mouseMoved(double d, double d2) {
      RusherHackClient.rusherHackClient.getThemeManager().getHudHandler().mouseMoved(d, d2);
   }

   @Override
   public void tick() {
      super.tick();
   }
}
