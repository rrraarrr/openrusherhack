package org.rusherhack.client.api.system;

import org.rusherhack.client.api.render.font.IFontRenderer;

public interface Fonts {
   IFontRenderer getClickGuiFontRenderer();

   IFontRenderer getVanillaFontRenderer();

   IFontRenderer getWindowFontRenderer();

   IFontRenderer getFontRenderer();

   IFontRenderer getHudFontRenderer();

   IFontRenderer getCustomFontRenderer();
}
