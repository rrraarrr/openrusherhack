package org.rusherhack.client.api.render;

import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.render.graphic.IGraphic;

public interface IRenderer2D extends IScissorable {
   boolean isBuilding();

   default void drawOutlinedRectangle(double d, double d2, double d3, double d4, float f, int n, int n2) {
      this.drawRectangle(d, d2, d3, d4, f, n, n2);
   }

   void begin(GuiGraphics graphics, IFontRenderer font);

   default void drawRectangleOutline(double d, double d2, double d3, double d4, float f, int n) {
      this.drawRectangle(d, d2, d3, d4, f, 0, n);
   }

   default void drawGraphicRectangle(IGraphic graphic, double d, double d2, double d3, double d4, double d5) {
      this.drawGraphicRectangle(graphic, d, d2, d3, d4, 1.0F, d5);
   }

   default void drawCircleOutline(double d, double d2, double d3, float f, int n) {
      this.drawCircle(d, d2, d3, f, 0, n);
   }

   default void drawRectangle(double d, double d2, double d3, double d4, int n) {
      this.drawRectangle(d, d2, d3, d4, 0.0F, n, 0);
   }

   default void drawCircle(double d, double d2, double d3, int n) {
      this.drawCircle(d, d2, d3, 0.0F, n, 0);
   }

   default void drawRoundedRectangle(double d, double d2, double d3, double d4, double d5, int n) {
      this.drawRoundedRectangle(d, d2, d3, d4, d5, 0.0F, n, 0);
   }

   void drawEllipse(double d, double d2, double d3, double d4, float f, int n, int n2);

   void begin(Matrix3x2fStack pose);

   void drawLine(double d, double d2, double d3, double d4, float f, int n);

   IFontRenderer getFontRenderer();

   void flushQueue();

   default void drawGraphicRectangle(IGraphic graphic, double d, double d2, double d3, double d4) {
      this.drawGraphicRectangle(graphic, d, d2, d3, d4, 0.0);
   }

   default void drawOutlinedCircle(double d, double d2, double d3, float f, int n, int n2) {
      this.drawCircle(d, d2, d3, f, n, n2);
   }

   void begin(Matrix3x2fStack pose, IFontRenderer font);

   default void drawTriangleOutline(double d, double d2, double d3, double d4, float f, int n) {
      this.drawTriangle(d, d2, d3, d4, f, 0, n);
   }

   void drawGraphicRectangle(IGraphic graphic, double d, double d2, double d3, double d4, float f, double d5);

   default void drawEllipse(double d, double d2, double d3, double d4, int n) {
      this.drawEllipse(d, d2, d3, d4, 0.0F, n, 0);
   }

   void drawTriangle(double d, double d2, double d3, double d4, float f, int n, int n2);

   void begin(GuiGraphics graphics);

   void drawRectangle(double d, double d2, double d3, double d4, float f, int n, int n2);

   void drawGradientRectangle(double d, double d2, double d3, double d4, double d5, double d6, int n, int n2);

   default void drawTriangle(double d, double d2, double d3, double d4, int n) {
      this.drawTriangle(d, d2, d3, d4, 0.0F, n, 0);
   }

   default void drawOutlinedTriangle(double d, double d2, double d3, double d4, float f, int n, int n2) {
      this.drawTriangle(d, d2, d3, d4, f, n, n2);
   }

   void end();

   default void drawCircle(double d, double d2, double d3, float f, int n, int n2) {
      this.drawEllipse(d, d2, d3, d3, f, n, n2);
   }

   void queue(Runnable task);

   void drawRoundedRectangle(double d, double d2, double d3, double d4, double d5, float f, int n, int n2);
}
