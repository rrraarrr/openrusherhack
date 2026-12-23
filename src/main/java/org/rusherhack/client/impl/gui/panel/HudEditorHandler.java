package org.rusherhack.client.impl.gui.panel;
import org.rusherhack.client.impl.gui.screen.HudEditorScreen;
import org.rusherhack.client.impl.util.switchmap.HudEditorHandlerSwitchMap;
import org.rusherhack.client.impl.module.client.CustomFont;
import org.rusherhack.client.impl.module.client.HUD;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.hud.HudElement;
import org.rusherhack.client.api.feature.hud.HudElement$Alignment;
import org.rusherhack.client.api.feature.hud.HudElement$SnapPoint;
import org.rusherhack.client.api.feature.hud.ListHudElement;
import org.rusherhack.client.api.feature.hud.ListHudElement$ListItem;
import org.rusherhack.client.api.feature.hud.ResizeableHudElement;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.ui.ElementBase;
import org.rusherhack.client.api.ui.hud.HudHandlerBase;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;
import org.rusherhack.client.impl.render.BlurRenderer;
import org.rusherhack.core.utils.ColorUtils;

public final class HudEditorHandler extends HudHandlerBase {
   ElementBase elementBase;
   private final HudManagerPanelHandler hudManagerPanelHandler;
   private boolean managerFocused;
   private final HashMap<HudElement$SnapPoint, Double> hashMap;

   @Override
   public boolean isElementHovered(HudElement hudElement, double d, double d2) {
      if (this.elementBase == hudElement) {
         return true;
      } else {
         return false;
      }
   }

   private void applySnapPosition(HudElement hudElement, HudElement$SnapPoint snapPoint, double d) {
      Window window = Globals.mc.getWindow();
      hudElement.getX();
      hudElement.getY();
      int n = Globals.mc.screen instanceof ChatScreen ? 13 : 0;
      if (snapPoint != null) {
         int n2 = window.getGuiScaledWidth();
         int n3 = window.getGuiScaledHeight();
         double d2 = 0.0;
         double d3 = 0.0;
         double d4;
         switch (HudEditorHandlerSwitchMap.ints[snapPoint.ordinal()]) {
            case 1:
               d2 = n2 / 2.0 - hudElement.getScaledWidth() / 2.0;
               d4 = d3 = 0.0;
               break;
            case 2:
               d2 = n2;
               d4 = d3 = 0.0;
               break;
            case 3:
               d2 = snapPoint.x;
               d4 = d3 = n3 - n;
               break;
            case 4:
               d2 = n2;
               d3 = n3 - n;
            default:
               d4 = d3;
         }

         double d5;
         HudElement hudElement2;
         if (d4 == 0.0) {
            d5 = d;
            hudElement2 = hudElement;
         } else {
            d5 = d3 - d;
            hudElement2 = hudElement;
         }

         hudElement2.setX(d2);
         hudElement.setY(d5);
      } else {
         boolean flag = !(!(Boolean)HUD.clamping.getValue() && (!hudElement.isDragging() || InputConstants.isKeyDown(window, 340) || InputConstants.isKeyDown(window, 344)));

         if (flag) {
            this.clampToScreen(hudElement);
         }
      }
   }

   private HudElement$SnapPoint findNearestSnapPoint(HudElement hudElement) {
      Window window = Globals.mc.getWindow();
      double d = HUD.range.getValue().intValue();
      HudElement$SnapPoint snapPoint = null;
      HudElement$SnapPoint[] snapPoints;
      int n = (snapPoints = HudElement$SnapPoint.values()).length;

      for (int i = 0; i < n; i++) {
         HudElement$SnapPoint snapPoint2 = snapPoints[i];
         double d2 = hudElement.getStartX();
         double d3 = hudElement.getStartY();
         double d4 = d2 + snapPoint2.x * hudElement.getScaledWidth();
         double d5 = d3 + snapPoint2.y * hudElement.getScaledHeight();
         double d6 = d4 - snapPoint2.x * window.getGuiScaledWidth();
         double d7 = d5 - snapPoint2.y * window.getGuiScaledHeight();
         if (snapPoint2 == HudElement$SnapPoint.TOP_CENTER) {
            d6 = Math.abs(Math.abs(d6) - hudElement.getScaledWidth() / 3.0);
         }

         double d8;
         if ((d8 = Math.sqrt(d6 * d6 + d7 * d7)) < d) {
            d = d8;
            snapPoint = snapPoint2;
         }
      }

      return snapPoint;
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      boolean flag = false;
      if (this.managerFocused) {
         flag = this.hudManagerPanelHandler.mouseClicked(d, d2, n);
      }

      if (!flag && this.consumeMouseClick(d, d2, n)) {
         flag = true;
         this.managerFocused = false;
      }

      if (!flag && !this.managerFocused) {
         flag = this.hudManagerPanelHandler.mouseClicked(d, d2, n);
         this.managerFocused = true;
      }

      return flag;
   }

   public HudEditorHandler(ClassicTheme classicTheme) {
      super(true);

      this.hashMap = new HashMap<>(5);
      this.managerFocused = false;
      this.elementBase = null;
      this.hudManagerPanelHandler = new HudManagerPanelHandler(this, classicTheme);
   }

   private ElementBase findHoveredElement(double d, double d2) {
      float f = this.hudManagerPanelHandler.getScale();
      boolean flag = this.hudManagerPanelHandler.isElementHovered(this.hudManagerPanelHandler.classicPanel, d / f, d2 / f);
      if (this.managerFocused && flag) {
         return this.hudManagerPanelHandler.classicPanel;
      }

      Iterator it = Lists.reverse(this.getElements()).iterator();

      HudElement hudElement;
      label33:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            hudElement = (HudElement)it.next();
            if (this.isEnabled(hudElement)) {
               if (super.isElementHovered(hudElement, d, d2)) {
                  break label33;
               }
               continue label33;
            }
         }

         if (!this.managerFocused && flag) {
            return this.hudManagerPanelHandler.classicPanel;
         }

         return null;
      }

      return hudElement;
   }

   @Override
   public void setDefaultPositions() {
      super.setDefaultPositions();
   }

   private void clampToScreen(HudElement hudElement) {
      Window window = Globals.mc.getWindow();
      double x = hudElement.getX();
      double y = hudElement.getY();
      double d;
      if (x < 0.0) {
         d = y;
         hudElement.setX(0.0);
      } else {
         if (x > window.getGuiScaledWidth()) {
            hudElement.setX(window.getGuiScaledWidth());
         }

         d = y;
      }

      if (d < 0.0) {
         hudElement.setY(0.0);
      } else {
         if (y > window.getGuiScaledHeight()) {
            hudElement.setY(window.getGuiScaledHeight());
         }
      }
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      IRenderer2D renderer = this.getRenderer();
      Window window = Globals.mc.getWindow();
      GuiGraphics graphics = context.graphics();
      Matrix3x2fStack pose = context.pose();
      if ((Boolean)ClassicTheme.blur.getValue() && !(Boolean)ClassicTheme.screen.getValue()) {
         float f = this.hudManagerPanelHandler.getScale();
         BlurRenderer.INSTANCE.begin();
         float f2 = (float)this.hudManagerPanelHandler.classicPanel.getX() * f;
         float f3 = (float)this.hudManagerPanelHandler.classicPanel.getY() * f;
         float f4 = (float)this.hudManagerPanelHandler.classicPanel.getWidth() * f;
         float f5 = (float)this.hudManagerPanelHandler.classicPanel.getHeight() * f;
         BlurRenderer.INSTANCE.addRect(f2, f3, f2 + f4, f3 + f5);
         BlurRenderer.INSTANCE.end();
         BlurRenderer.INSTANCE.applyBlur(ClassicTheme.strength.getValue());
      }

      IFontRenderer font = RusherHackClient.rusherHackClient.getThemeManager().getClickGuiHandler().getFontRenderer();
      renderer.begin(graphics, font);
      font.setDefaultShadowState((Boolean)CustomFont.INSTANCE.shadowSetting.getValue());
      double d3 = HUD.range.getValue().intValue();
      int n = HUD.color.getValue().darker().getRGB();
      HudElement$SnapPoint[] snapPoints;
      int n2 = (snapPoints = HudElement$SnapPoint.values()).length;

      for (int i = 0; i < n2; ) {
         HudElement$SnapPoint snapPoint = snapPoints[i];
         double d4 = snapPoint.x * window.getGuiScaledWidth();
         double d5 = snapPoint.y * window.getGuiScaledHeight();
         pose.pushMatrix();
         pose.translate((float)d4, (float)d5);
         i++;
         renderer.drawCircle(0.0, 0.0, d3, n);
         pose.popMatrix();
      }

      if (!this.managerFocused) {
         this.hudManagerPanelHandler.render(context, d, d2);
      }

      renderer.end();
      this.renderElements(context, d, d2);
      if (this.managerFocused) {
         boolean flag;
         if (!(flag = renderer.isBuilding())) {
            renderer.begin(graphics, font);
            font.setDefaultShadowState((Boolean)CustomFont.INSTANCE.shadowSetting.getValue());
         }

         this.hudManagerPanelHandler.render(context, d, d2);
         if (!flag) {
            renderer.end();
         }
      }
   }

   @Override
   public void renderHudElement(HudElement hudElement, RenderContext context, double d, double d2) {
      context.pose();
      HudElement$SnapPoint snapPoint = hudElement.getSnapPoint();
      this.hashMap.putIfAbsent(snapPoint, 0.0);
      double d3 = this.hashMap.get(snapPoint);
      this.applySnapPosition(hudElement, snapPoint, d3);
      this.hashMap.replace(snapPoint, d3 + hudElement.getScaledHeight());
      super.renderHudElement(hudElement, context, d, d2);
   }

   public boolean handleElementMouseMove(HudElement hudElement, double d, double d2) {
      boolean flag = super.consumeElementMouseMove(hudElement, d, d2);
      Window window = Globals.mc.getWindow();
      boolean flag2 = !(!(Boolean)HUD.clamping.getValue() && (!hudElement.isDragging() || InputConstants.isKeyDown(window, 340) || InputConstants.isKeyDown(window, 344)));

      if (flag2) {
         this.clampToScreen(hudElement);
      }

      return flag;
   }

   public void renderPart(RenderContext context, int n) {
   }

   @Override
   public void renderHudElementBackground(HudElement hudElement, RenderContext context, IRenderer2D renderer, double d, double d2, int n) {
      hudElement.getFontRenderer().setDefaultShadowState((Boolean)CustomFont.INSTANCE.shadow.getValue());
      if ((Boolean)HUD.background.getValue() || Globals.mc.screen instanceof HudEditorScreen) {
         if (hudElement.shouldDrawBackground()) {
            if (hudElement instanceof ListHudElement listHudElement && Globals.mc.level != null) {
               this.forEachListItemRect(listHudElement, a -> {
                  double[] doubles = a;
                  double d3 = doubles[0];
                  renderer.drawRectangle(d3, doubles[1], doubles[2], doubles[3], 1.0F, n, n);
               });
            } else {
               renderer.drawRectangle(0.0, 0.0, d, d2, 1.0F, n, n);
            }
         }
      }
   }

   public boolean handleElementMouseRelease(HudElement hudElement, double d, double d2, int n) {
      Window window = Globals.mc.getWindow();
      boolean flag = (Boolean)HUD.snapping.getValue() && !InputConstants.isKeyDown(window, 340) && !InputConstants.isKeyDown(window, 344);

      boolean flag2 = flag;
      if (flag2 && hudElement.isDragging() && n == 0) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag3 = flag;
      if (flag3) {
         HudElement$SnapPoint snapPoint = this.findNearestSnapPoint(hudElement);
         hudElement.setSnapPoint(snapPoint);
      }

      super.consumeElementMouseRelease(hudElement, d, d2, n);
      return false;
   }

   @Override
   public void initialize() {
      super.initialize();
   }

   @Override
   public void renderElements(RenderContext context, double d, double d2) {
      this.hashMap.clear();
      this.elementBase = this.findHoveredElement(d, d2);
      if ((Boolean)HUD.blur.getValue() && ((Boolean)HUD.background.getValue() || Globals.mc.screen instanceof HudEditorScreen)) {
         BlurRenderer.INSTANCE.begin();
         Iterator it = this.getElements().iterator();

         while (it.hasNext()) {
            HudElement hudElement = (HudElement)it.next();
            if (!this.isEnabled(hudElement)) {
            } else {
               float f = (float)hudElement.getStartX();
               float f2 = (float)hudElement.getStartY();
               if (Globals.mc.player != null && Globals.mc.level != null && hudElement instanceof ListHudElement listHudElement) {
                  this.forEachListItemRect(listHudElement, a -> {
                     double[] doubles = a;
                     BlurRenderer blurRenderer = BlurRenderer.INSTANCE;
                     float f3 = (float)(f + doubles[0]);
                     double d3 = f2;
                     float f4 = (float)(d3 + doubles[1]);
                     float f5 = (float)(f + doubles[0] + doubles[2] * listHudElement.getScale());
                     double d4 = f2;
                     blurRenderer.addRect(f3, f4, f5, (float)(d4 + doubles[1] + doubles[3] * listHudElement.getScale()));
                  });
               } else {
                  float f6 = (float)hudElement.getScaledWidth();
                  float f7 = (float)hudElement.getScaledHeight();
                  BlurRenderer.INSTANCE.addRect(f, f2, f + f6, f2 + f7);
               }
            }
         }

         BlurRenderer.INSTANCE.end();
         BlurRenderer.INSTANCE.applyBlur(ClassicTheme.strength.getValue());
      }

      super.renderElements(context, d, d2);
      Matrix3x2fStack pose = context.pose();
      GuiGraphics graphics = context.graphics();
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      if (Globals.mc.screen instanceof HudEditorScreen) {
         boolean flag;
         if (!(flag = renderer.isBuilding())) {
            renderer.begin(graphics, font);
         }

         Iterator it2 = this.getElements().iterator();

         label53:
         while (true) {
            for (Iterator it3 = it2; it3.hasNext(); it3 = it2) {
               HudElement hudElement2 = (HudElement)it2.next();
               if (this.isEnabled(hudElement2)) {
                  if (hudElement2 instanceof ResizeableHudElement resizeableHudElement) {
                     pose.pushMatrix();
                     pose.translate((float)hudElement2.getStartX(), (float)hudElement2.getStartY());
                     double d5 = hudElement2.getScaledWidth();
                     double d6 = hudElement2.getScaledHeight();
                     if (hudElement2.isHovered(d, d2) && resizeableHudElement.isHoveredOverIndicator(d, d2)) {
                        int color = HUD.color.getValueRGB();
                        if (resizeableHudElement.isResizing()) {
                           color = ColorUtils.interpolateColor(color, -1056964609, 0.5);
                        }

                        renderer.drawRectangle(d5 - 6.0, d6 - 6.0, 6.0, 6.0, color);
                     }

                     renderer.drawLine(d5 - 6.0, d6, d5, d6 - 6.0, 0.5F, -1);
                     renderer.drawLine(d5 - 4.0, d6, d5, d6 - 4.0, 0.5F, -1);
                     renderer.drawLine(d5 - 2.0, d6, d5, d6 - 2.0, 0.5F, -1);
                     pose.popMatrix();
                  }
                  continue label53;
               }
            }

            if (!flag) {
               renderer.end();
            }
            break;
         }
      }
   }

   @Override
   public Color getBackgroundColor(HudElement hudElement, double d, double d2) {
      boolean flag = hudElement instanceof ResizeableHudElement && ((ResizeableHudElement)hudElement).isResizing();

      int color = HUD.color.getValueRGB();
      if (hudElement.isHovered(d, d2) && hudElement == this.elementBase && !flag) {
         color = ColorUtils.transparency(color, Math.min(HUD.color.getAlpha() + 50, 255));
         if (hudElement.isDragging()) {
            color = ColorUtils.interpolateColor(color, -1056964609, 0.5);
         }
      }

      return new Color(color, true);
   }

   private void forEachListItemRect(ListHudElement listHudElement, Consumer<double[]> consumer) {
      HudElement$Alignment alignment;
      boolean flag = !((alignment = listHudElement.getAlignment()) == null || !alignment.equals(HudElement$Alignment.BOTTOM_LEFT) && !alignment.equals(HudElement$Alignment.BOTTOM_RIGHT));

      boolean flag2 = (boolean)flag;
      double d = 0.0;
      double d2 = 0.0;
      double d3 = 0.0;

      for (int i = 0; i < listHudElement.getMembers().size(); ) {
         ListHudElement$ListItem listItem;
         double width = (listItem = listHudElement.getMembers().get(i)).getWidth();
         int size = listHudElement.getMembers().size();
         if (i == size - 1) {
            flag = true;
         } else {
            flag = false;
         }

         boolean flag3 = flag;
         if (width > d3) {
            d3 = width;
         }

         if (alignment != null) {
            d = switch (HudEditorHandlerSwitchMap.ints2[alignment.ordinal()]) {
               case 1, 2 -> -(width - width) + 1.0;
               case 3, 4 -> listHudElement.getWidth() - width - 1.0;
               case 5 -> listHudElement.getWidth() / 2.0 - width / 2.0;
               default -> throw new MatchException(null, null);
            };
         }

         double d4 = width + 2.0;
         double d5 = listItem.getHeight() + 1.0;
         byte b;
         if (flag3) {
            b = 1;
         } else {
            b = 0;
         }

         double d6 = d5 + b;
         double d7 = d - 1.0;
         double d8 = flag2 ? listHudElement.getHeight() - d2 - d6 : d2;
         double[] doubles = new double[]{d7, 0.0, 0.0, 0.0};
         doubles[1] = d8;
         doubles[2] = d4;
         doubles[3] = d6;
         consumer.accept(doubles);
         i++;
         d2 += d6;
      }
   }

   @Override
   public PanelHandlerBase<?> getHudManagerPanel() {
      return this.hudManagerPanelHandler;
   }

   @Override
   public boolean consumeElementMouseMove(org.rusherhack.client.api.feature.hud.HudElement hudElement, double d, double d2) { return this.handleElementMouseMove(hudElement, d, d2); }
   @Override
   public boolean consumeElementMouseRelease(org.rusherhack.client.api.feature.hud.HudElement hudElement, double d, double d2, int n) { return this.handleElementMouseRelease(hudElement, d, d2, n); }
}
