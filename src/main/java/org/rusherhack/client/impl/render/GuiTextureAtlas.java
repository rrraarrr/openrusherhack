package org.rusherhack.client.impl.render;

import com.github.weisj.jsvg.rh.SVGDocument;
import com.github.weisj.jsvg.rh.parser.LoaderContext;
import com.github.weisj.jsvg.rh.parser.SVGLoader;
import com.github.weisj.jsvg.rh.view.FloatSize;
import com.github.weisj.jsvg.rh.view.ViewBox;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import org.rusherhack.client.api.render.graphic.IGraphic;
import org.rusherhack.client.api.render.graphic.VectorGraphic;

public final class GuiTextureAtlas {
   private static final Map<IGraphic, CachedFontTexture> iGraphicMap = Collections.synchronizedMap(new IdentityHashMap<>());

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneaky(Throwable t) throws E {
      throw (E)t;
   }

   private static NativeImage rasterizeSvg(VectorGraphic vectorGraphic) {
      String str;
      try (InputStream inputStream = vectorGraphic.openInputStream()) {
         str = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
      } catch (IOException e) {
         throw sneaky(e);
      }

      SVGDocument svgDocument;
      try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(str.getBytes(StandardCharsets.UTF_8))) {
         svgDocument = new SVGLoader().load(byteArrayInputStream, URI.create("rusherhack:/graphic.svg"), LoaderContext.createDefault());
      } catch (IOException e2) {
         throw sneaky(e2);
      }

      if (svgDocument == null) {
         throw sneaky(new IOException("Failed to parse SVG graphic"));
      }

      FloatSize size = svgDocument.size();
      int n = Math.max(1, Math.round(size.width));
      int n2 = Math.max(1, Math.round(size.height));
      vectorGraphic.setSvgWidth(n);
      vectorGraphic.setSvgHeight(n2);
      float f = Math.max((float)vectorGraphic.getWidth() / n, (float)vectorGraphic.getHeight() / n2);
      int n3 = Math.max(1, Math.round(n * f));
      int n4 = Math.max(1, Math.round(n2 * f));
      BufferedImage image = new BufferedImage(n3, n4, 2);
      Graphics2D graphics2D = image.createGraphics();
      try {
         graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
         graphics2D.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
         svgDocument.render(null, graphics2D, new ViewBox(0.0F, 0.0F, n3, n4));
      } finally {
         graphics2D.dispose();
      }
      NativeImage image2 = new NativeImage(Format.RGBA, n3, n4, false);
      for (int y = 0; y < n4; y++) {
         for (int x = 0; x < n3; x++) {
            image2.setPixel(x, y, image.getRGB(x, y));
         }
      }
      return image2;
   }

   private GuiTextureAtlas() {
   }

   private static NativeImage loadGraphicImage(IGraphic graphic) {
      if (graphic instanceof VectorGraphic vg) {
         return rasterizeSvg(vg);
      }
      try (InputStream inputStream = graphic.openInputStream()) {
         return NativeImage.read(inputStream);
      } catch (IOException e) {
         throw sneaky(e);
      }
   }

   public static CachedFontTexture getOrCreateTexture(IGraphic param0) {
if (param0 == null) {
   return null;
}
CachedFontTexture cached = iGraphicMap.get(param0);
if (cached != null) {
   return cached;
}
try (com.mojang.blaze3d.platform.NativeImage img = loadGraphicImage(param0)) {
   if (img == null) {
      return null;
   }
   CachedFontTexture tex = new CachedFontTexture();
   tex.uploadImage(img);
   iGraphicMap.put(param0, tex);
   return tex;
} catch (Exception e) {
   org.rusherhack.client.RusherHackClient.logger.error("Failed to cache graphic texture", new Object[]{e});
   return null;
}
   }
}
