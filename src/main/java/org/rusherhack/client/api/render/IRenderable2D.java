package org.rusherhack.client.api.render;

import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.render.font.IFontRenderer;

public interface IRenderable2D {
   void render(RenderContext context, double d, double d2);

   default void render(RenderContext context) {
      this.render(context, -1.0, -1.0);
   }

   default IRenderer2D getRenderer() {
      return RusherHackAPI.getRenderer2D();
   }

   default IFontRenderer getFontRenderer() {
      return RusherHackAPI.fonts().getFontRenderer();
   }
}
