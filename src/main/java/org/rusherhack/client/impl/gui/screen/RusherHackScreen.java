package org.rusherhack.client.impl.gui.screen;
import org.rusherhack.client.impl.gui.dock.HudEditorDock;
import org.rusherhack.client.impl.gui.panel.ClassicTheme;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.graphic.IGraphic;
import org.rusherhack.client.impl.render.BlurRenderer;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.interfaces.IReferenceable;

public abstract class RusherHackScreen extends Screen implements Globals, INamed, IReferenceable {
   private Screen screen;
   private IGraphic graphic;
   private final String name;
   private String displayName;

   public void renderBlur() {
      if ((Boolean)ClassicTheme.blur.getValue() && (Boolean)ClassicTheme.screen.getValue()) {
         BlurRenderer.INSTANCE.begin();
         BlurRenderer.INSTANCE.addRect(0.0F, 0.0F, Globals.mc.getWindow().getGuiScaledWidth(), Globals.mc.getWindow().getGuiScaledHeight());
         BlurRenderer.INSTANCE.end();
         BlurRenderer.INSTANCE.applyBlur(ClassicTheme.strength.getValue());
      }
   }

   @Override
   public void init() {
      HudEditorDock hudEditorDock = RusherHackClient.rusherHackClient.getThemeManager().getHudEditorDock();
      hudEditorDock.setExpanded(true);
      super.init();
   }

   @Override
   public String getName() {
      return this.name;
   }

   public void renderDock(GuiGraphics graphics, int n, int n2, float f) {
      RusherHackClient.rusherHackClient.getThemeManager().getHudEditorDock().render(new RenderContext(graphics, f), n, n2);
   }

   public void setDisplayName(String str) {
      this.displayName = str;
   }

   public void setGraphic(IGraphic graphic2) {
      this.graphic = graphic2;
   }

   public RusherHackScreen(String str, IGraphic graphic2) {
      super(Component.literal(str));

      this.name = str.replace(" ", "_").toLowerCase();
      this.displayName = str;
      this.graphic = graphic2;
      this.screen = null;
   }

   @Override
   public String getDisplayName() {
      return this.displayName;
   }

   @Override
   public String getReferenceKey() {
      return String.format("ui.screen.%s", new Object[]{this.getName()});
   }

   public float getGuiScale() {
      return 1.0F;
   }

   @Override
   public void onClose() {
      RusherHackClient.rusherHackClient.getThemeManager().getHudEditorDock().setExpanded(false);
      Globals.mc.setScreen(this.screen);
      this.screen = null;
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
      double d = mouseButtonEvent.x();
      double d2 = mouseButtonEvent.y();
      int n = mouseButtonEvent.button();
      HudEditorDock hudEditorDock;
      if ((hudEditorDock = RusherHackClient.rusherHackClient.getThemeManager().getHudEditorDock()).isHovered(d, d2) && hudEditorDock.mouseClicked(d, d2, n)) {
         return true;
      } else {
         return super.mouseClicked(mouseButtonEvent, flag);
      }
   }

   @Override
   public boolean isPauseScreen() {
      return this.screen != null ? this.screen.isPauseScreen() : false;
   }

   @Override
   public void resize(int n, int n2) {
      if (this.screen != null) {
         this.screen.resize(n, n2);
      }

      super.resize(n, n2);
   }

   @Override
   public void render(GuiGraphics graphics, int n, int n2, float f) {
      if (this.screen != null) {
         this.screen.renderBackground(graphics, n, n2, f);
         this.screen.render(graphics, -1, -1, f);
      }

      this.renderBlur();
      super.render(graphics, n, n2, f);
      this.renderDock(graphics, n, n2, f);
   }

   public void setParentScreen(Screen screen2) {
      if (screen2 instanceof RusherHackScreen) {
         screen2 = ((RusherHackScreen)screen2).screen;
      }

      this.screen = screen2;
   }

   public RusherHackScreen(String str) {
      this(str, null);
   }

   @Override
   public void tick() {
      if (this.screen != null) {
         this.screen.tick();
      }

      super.tick();
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
      return super.mouseDragged(mouseButtonEvent, d, d2);
   }

   public IGraphic getGraphic() {
      return this.graphic;
   }

   @Override
   public void renderBackground(GuiGraphics graphics, int n, int n2, float f) {
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
      return super.mouseReleased(mouseButtonEvent);
   }
}
