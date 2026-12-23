package org.rusherhack.client.api.ui.hud;

import com.google.common.collect.ImmutableList;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.HudElement;
import org.rusherhack.client.api.feature.hud.ListHudElement;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.ElementHandlerBase;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;
import org.rusherhack.core.setting.Setting;

public abstract class HudHandlerBase extends ElementHandlerBase<HudElement> {
   private IFontRenderer fontRenderer = null;
   public boolean shouldResortLists = false;

   public void renderElement(HudElement hudElement, RenderContext context, double d, double d2) {
      Matrix3x2fStack pose = context.pose();
      double d3 = hudElement.getScale();
      pose.pushMatrix();
      pose.translate((float)hudElement.getStartX(), (float)hudElement.getStartY());
      pose.scale((float)d3, (float)d3);
      Matrix3x2fStack pose2;
      if (this.shouldRenderPrimitively()) {
         pose2 = pose;
         this.renderPrimitiveHudElement(hudElement, context, d, d2);
      } else {
         this.renderHudElement(hudElement, context, d, d2);
         pose2 = pose;
      }

      pose2.popMatrix();
      if (hudElement instanceof ListHudElement listHudElement && this.shouldResortLists) {
         listHudElement.resort();
      }
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      boolean flag = super.keyTyped(n, n2, n3);
      PanelHandlerBase panelHandlerBase = this.getHudManagerPanel();
      if (!flag && panelHandlerBase != null) {
         flag = panelHandlerBase.keyTyped(n, n2, n3);
      }

      return flag;
   }

   @Override
   public void tick() {
      PanelHandlerBase panelHandlerBase;
      if ((panelHandlerBase = this.getHudManagerPanel()) != null) {
         panelHandlerBase.tick();
      }

      super.tick();
   }

   public HudHandlerBase(boolean flag) {
      super(flag);
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      PanelHandlerBase panelHandlerBase;
      if ((panelHandlerBase = this.getHudManagerPanel()) != null) {
         IRenderer2D renderer = this.getRenderer();
         IFontRenderer font = this.getFontRenderer();
         context.pose();
         boolean flag;
         if (!(flag = renderer.isBuilding())) {
            renderer.begin(context.graphics(), font);
         }

         panelHandlerBase.render(context, d, d2);
         if (!flag) {
            renderer.end();
         }
      }

      this.renderElements(context, d, d2);
   }

   public PanelHandlerBase<?> getHudManagerPanel() {
      return RusherHackAPI.getThemeManager().getDefaultTheme().getHudHandler().getHudManagerPanel();
   }

   @Override
   public void mouseMoved(double d, double d2) {
      PanelHandlerBase panelHandlerBase;
      if ((panelHandlerBase = this.getHudManagerPanel()) != null) {
         panelHandlerBase.mouseMoved(d, d2);
      }

      this.consumeMouseMove(d, d2);
   }

   @Override
   public void setDefaultPositions() {
      PanelHandlerBase panelHandlerBase;
      if ((panelHandlerBase = this.getHudManagerPanel()) != null) {
         panelHandlerBase.setDefaultPositions();
      }
   }

   public Color getBackgroundColor(HudElement hudElement, double d, double d2) {
      return RusherHackAPI.getHudManager().getBackgroundColor();
   }

   @Override
   public boolean charTyped(char ch) {
      boolean flag = super.charTyped(ch);
      PanelHandlerBase panelHandlerBase = this.getHudManagerPanel();
      if (!flag && panelHandlerBase != null) {
         flag = panelHandlerBase.charTyped(ch);
      }

      return flag;
   }

   @Override
   public IFontRenderer getFontRenderer() {
      return RusherHackAPI.fonts().getHudFontRenderer();
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      boolean flag = this.consumeMouseScroll(d, d2, d3);
      PanelHandlerBase panelHandlerBase = this.getHudManagerPanel();
      if (!flag && panelHandlerBase != null) {
         flag = panelHandlerBase.mouseScrolled(d, d2, d3);
      }

      return flag;
   }

   public void renderPrimitiveHudElement(HudElement hudElement, RenderContext context, double d, double d2) {
      IRenderer2D renderer = hudElement.getRenderer();
      IFontRenderer font = hudElement.getFontRenderer();
      boolean flag = renderer.isBuilding();
      Color color = this.getBackgroundColor(hudElement, d, d2);
      if (!flag) {
         renderer.begin(context.graphics(), font);
      }

      double d3 = font.getStringWidth(hudElement.getDisplayName());
      double d4 = font.getFontHeight() + 2.0;

      try {
         double width = hudElement.getWidth();
         double height = hudElement.getHeight();
         if (width > d3) {
            d3 = width;
         }

         if (height > d4) {
            d4 = height;
         }
      } catch (Throwable e) {
      }

      this.renderHudElementBackground(hudElement, context, renderer, d3, d4, color.getRGB());
      font.drawString(hudElement.getDisplayName(), 0.0, 0.0, -1);
      if (!flag) {
         renderer.end();
      }
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      boolean flag = this.consumeMouseClick(d, d2, n);
      PanelHandlerBase panelHandlerBase = this.getHudManagerPanel();
      if (!flag && panelHandlerBase != null) {
         flag = panelHandlerBase.mouseClicked(d, d2, n);
      }

      return flag;
   }

   public boolean isElementHovered(HudElement hudElement, double d, double d2) {
      double d3 = hudElement.getStartX();
      double d4 = hudElement.getStartY();
      double d5 = hudElement.getScaledWidth();
      double d6 = hudElement.getScaledHeight();
      if (d >= d3 && d <= d3 + d5 && d2 >= d4 && d2 <= d4 + d6) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void initialize() {
      PanelHandlerBase panelHandlerBase;
      if ((panelHandlerBase = this.getHudManagerPanel()) != null) {
         panelHandlerBase.initialize();
      }
   }

   public void renderHudElementBackground(HudElement hudElement, RenderContext context, IRenderer2D renderer, double d, double d2, int n) {
      renderer.drawRectangle(0.0, 0.0, hudElement.getWidth(), hudElement.getHeight(), 1.0F, n, n);
   }

   @Override
   public void renderElements(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      if (!this.shouldResortLists) {
         boolean flag = this.fontRenderer != null && this.fontRenderer != font && !this.shouldRenderPrimitively();

         this.shouldResortLists = flag;
      }

      this.fontRenderer = font;
      renderer.begin(context.graphics(), font);
      Iterator it = this.getElements().iterator();

      while (it.hasNext()) {
         HudElement hudElement = (HudElement)it.next();
         if (!this.isEnabled(hudElement)) {
         } else {
            this.renderElement(hudElement, context, d, d2);
         }
      }

      renderer.end();
   }

   @Override
   public void mouseReleased(double d, double d2, int n) {
      PanelHandlerBase panelHandlerBase;
      if ((panelHandlerBase = this.getHudManagerPanel()) != null) {
         panelHandlerBase.mouseReleased(d, d2, n);
      }

      this.consumeMouseRelease(d, d2, n);
   }

   public boolean shouldRenderPrimitively() {
      if (Globals.mc.player != null && Globals.mc.level != null) {
         return false;
      }

      return true;
   }

   @Override
   public List<HudElement> getElements() {
      return ImmutableList.copyOf(RusherHackAPI.getHudManager().getFeatures());
   }

   public boolean consumeElementMouseClick(HudElement hudElement, double d, double d2, int n) {
      if (hudElement.isHovered(d, d2) && super.consumeElementMouseClick(hudElement, d, d2, n)) {
         return true;
      } else {
         return false;
      }
   }

   public void moveElementToTop(HudElement hudElement) {
      RusherHackAPI.getHudManager().moveToTop(hudElement);
   }

   public void renderHudElement(HudElement hudElement, RenderContext context, double d, double d2) {
      IRenderer2D renderer = hudElement.getRenderer();
      IFontRenderer font = hudElement.getFontRenderer();
      boolean flag = renderer.isBuilding();
      context.pose();
      if (!flag) {
         renderer.begin(context.graphics(), font);
      }

      int n = this.getBackgroundColor(hudElement, d, d2).getRGB();
      this.renderHudElementBackground(hudElement, context, renderer, hudElement.getWidth(), hudElement.getHeight(), n);
      hudElement.render(context, d, d2);
      if (!flag) {
         renderer.end();
      }
   }
}
