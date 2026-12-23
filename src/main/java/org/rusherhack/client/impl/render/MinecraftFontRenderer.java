package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphMetrics;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2f;
import org.rusherhack.client.TextureResource;
import org.rusherhack.client.api.accessors.render.IMixinGuiGraphics;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.impl.module.client.CustomFont;

public final class MinecraftFontRenderer implements IFontRenderer {
   private final TextureResource textureResource;
   private int fontSize;
   private GuiGraphics guiGraphics;
   private boolean defaultShadowState;
   private final Map<Integer, Font> integerMap;
   private final StringSplitter stringSplitter;
   private Font font;
   private static final int GLYPH_PADDING = 8;
   private double fontHeight;
   private int atlasY;
   private static final int INITIAL_ATLAS_SIZE = 512;
   private double baselineOffset;
   private static final int MAX_ATLAS_SIZE = 4096;
   private int atlasRowHeight;
   private final Map<GlyphAtlasPos, Double> glyphAtlasPosMap;
   private int atlasHeight;
   private boolean building;
   private static final int FONT_SCALE_DIVISOR = 2;
   private static final int OVERSAMPLE_FACTOR = 4;
   private FontFileEntry fontFileEntry;
   private static final int FALLBACK_CHAR = 63;
   private int atlasWidth;
   private int atlasX;
   public static final MinecraftFontRenderer minecraftFontRenderer = new MinecraftFontRenderer();
   private final Map<GlyphAtlasPos, GlyphRenderData> glyphAtlasPosMap2 = new HashMap<>();
   private final Map<GlyphAtlasPos, GlyphBitmap> glyphAtlasPosMap3;

   @Override
   public void setDefaultShadowState(boolean flag) {
      this.defaultShadowState = flag;
   }

   private NativeImage getAtlasPixels() {
      return this.textureResource.getDynamicTexture() != null ? this.textureResource.getDynamicTexture().getPixels() : null;
   }

   private void checkBuilding() {
      if (!this.isBuilding() || this.guiGraphics == null) {
         throw new IllegalStateException("Font renderer is not building");
      }

      if (this.font == null) {
         throw new IllegalStateException("No font has been selected");
      }
   }

   @Override
   public double getFontHeight() {
      return this.fontHeight;
   }

   private double getCharWidth(int n, Style style) {
      if (this.font == null) {
         return 0.0;
      }

      GlyphAtlasPos glyphAtlasPos = this.resolveGlyphKey(n, this.getStyleFlags(style));
      GlyphRenderData glyphRenderData;
      return (glyphRenderData = this.glyphAtlasPosMap2.get(glyphAtlasPos)) != null ? glyphRenderData.getAmount5() : this.glyphAtlasPosMap.computeIfAbsent(glyphAtlasPos, this::measureGlyphAdvance);
   }

   private int getStyleFlags(Style style) {
      byte b = 0;
      if (style.isBold()) {
         b |= 1;
      }

      if (style.isItalic()) {
         b |= 2;
      }

      return b;
   }

   private boolean growAtlas() {
      int n = this.atlasWidth;

      do {
         n = n <= 0 ? 512 : n * 2;
         if (n > 4096) {
            return false;
         }
      } while (!this.repackAtlas(n));

      return true;
   }

   private Font getDerivedFont(int n) {
      return this.integerMap.computeIfAbsent(n, a -> {
         byte b = 0;
         int n2 = a;
         if ((n2 & 1) != 0) {
            b |= 1;
         }

         if ((a & 2) != 0) {
            b |= 2;
         }

         return this.font.deriveFont(b, (float)(this.fontSize / 2.0 * 4.0));
      });
   }

   private double measureGlyphAdvance(GlyphAtlasPos glyphAtlasPos) {
      String str = new String(Character.toChars(glyphAtlasPos.getCount()));
      Font font2 = this.getDerivedFont(glyphAtlasPos.getCount2());
      FontRenderContext fontRenderContext = new FontRenderContext(null, true, true);
      return font2.createGlyphVector(fontRenderContext, str).getGlyphMetrics(0).getAdvanceX() / 4.0F;
   }

   private List<PositionedGlyph> createShadowGlyphs(List<PositionedGlyph> list) {
      ArrayList list2 = new ArrayList(list.size());
      double d = Math.toRadians(CustomFont.direction.getValue().intValue());
      double d2 = CustomFont.distance.getValue().floatValue();
      double d3 = Math.cos(d) * d2;
      double d4 = Math.sin(d) * d2;
      int value = CustomFont.alpha.getValue();
      Iterator it = list.iterator();

      while (it.hasNext()) {
         PositionedGlyph positionedGlyph = (PositionedGlyph)it.next();
         int n = positionedGlyph.getCount() >>> 24;
         int n2 = value * n / 255;
         list2.add(new PositionedGlyph(positionedGlyph.getGlyphRenderData(), positionedGlyph.getAmount() + d3, positionedGlyph.getAmount2() + d4, n2 << 24));
      }

      return list2;
   }

   @Override
   public boolean isBuilding() {
      return this.building;
   }

   private int resolveColor(int n, Style style) {
      TextColor textColor;
      return (textColor = style.getColor()) == null ? n : n & 0xFF000000 | textColor.getValue();
   }

   private void uploadAtlas() {
      if (this.textureResource.getDynamicTexture() != null) {
         this.textureResource.getDynamicTexture().upload();
      }
   }

   private void preloadAsciiGlyphs() {

      for (int i = 32; i < 127; ) {
         GlyphAtlasPos glyphAtlasPos = new GlyphAtlasPos(i, 0);
         i++;
         this.loadGlyph(glyphAtlasPos, false);
      }
   }

   @Override
   public void end() {
      if (!this.isBuilding()) {
         throw new IllegalStateException("Not building");
      }

      this.building = false;
      this.guiGraphics = null;
   }

   private void resetAtlas() {
      this.glyphAtlasPosMap2.clear();
      this.glyphAtlasPosMap.clear();
      this.glyphAtlasPosMap3.clear();
      this.integerMap.clear();
      this.textureResource.uploadImage(null);
      this.fontFileEntry = null;
      this.font = null;
      this.fontHeight = Math.max(1.0, this.fontSize / 2.0);
      this.baselineOffset = this.fontHeight * 0.7777777777777778;
      this.atlasWidth = 0;
      this.atlasHeight = 0;
      this.atlasX = 0;
      this.atlasY = 0;
      this.atlasRowHeight = 0;
   }

   private GlyphRenderData getOrLoadGlyph(int n, Style style) {
      return this.getOrLoadGlyph(n, this.getStyleFlags(style));
   }

   @Override
   public void scissorBox(double d, double d2, double d3, double d4) {
      this.checkBuilding();
      this.guiGraphics.enableScissor(Mth.floor(d), Mth.floor(d2), Mth.ceil(d + d3), Mth.ceil(d2 + d4));
   }

   @Override
   public boolean getDefaultShadowState() {
      return this.defaultShadowState;
   }

   private GlyphBitmap rasterizeGlyph(GlyphAtlasPos glyphAtlasPos) {
      MinecraftFontRenderer minecraftFontRenderer2 = this;
      String str = new String(Character.toChars(glyphAtlasPos.getCount()));
      Font font2 = minecraftFontRenderer2.getDerivedFont(glyphAtlasPos.getCount2());
      FontRenderContext fontRenderContext = new FontRenderContext(null, true, true);
      GlyphVector glyphVector;
      GlyphVector glyphVector2 = glyphVector = font2.createGlyphVector(fontRenderContext, str);
      GlyphMetrics glyphMetrics = glyphVector2.getGlyphMetrics(0);
      Rectangle rectangle = glyphVector2.getPixelBounds(fontRenderContext, 0.0F, 0.0F);
      int n = Math.max(0, Mth.ceil(rectangle.getWidth()));
      int n2 = Math.max(0, Mth.ceil(rectangle.getHeight()));
      double d = glyphMetrics.getAdvanceX() / 4.0F;
      minecraftFontRenderer2.glyphAtlasPosMap.put(glyphAtlasPos, d);
      if (n > 0 && n2 > 0) {
         int n3 = n + 16;
         int n4 = n2 + 16;
         BufferedImage image;
         Graphics2D graphics2D = (image = new BufferedImage(n3, n4, 2)).createGraphics();

         try {
            graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics2D.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics2D.setFont(font2);
            graphics2D.setColor(Color.WHITE);
            graphics2D.drawGlyphVector(glyphVector, (float)(8.0 - rectangle.getX()), (float)(8.0 - rectangle.getY()));
         } catch (Throwable e) {
            graphics2D.dispose();
            throw e;
         }

         graphics2D.dispose();
         return new GlyphBitmap(n3, n4, (rectangle.getX() - 8.0) / 4.0, (rectangle.getY() - 8.0) / 4.0, d, image);
      } else {
         return new GlyphBitmap(0, 0, 0.0, 0.0, d, null);
      }
   }

   private GlyphRenderData getOrLoadGlyph(int n, int n2) {
      if (this.font == null) {
         return GlyphRenderData.glyphRenderData;
      }

      GlyphAtlasPos glyphAtlasPos = this.resolveGlyphKey(n, n2);
      GlyphRenderData glyphRenderData;
      if ((glyphRenderData = this.glyphAtlasPosMap2.get(glyphAtlasPos)) != null) {
         return glyphRenderData;
      }

      this.loadGlyph(glyphAtlasPos, true);
      GlyphRenderData glyphRenderData2;
      return (glyphRenderData2 = this.glyphAtlasPosMap2.get(glyphAtlasPos)) != null ? glyphRenderData2 : GlyphRenderData.glyphRenderData;
   }

   private TextLineRenderData layoutLine(String str) {
      ArrayList list = new ArrayList(str.length());
      double d = 0.0;
      double d2 = Double.POSITIVE_INFINITY;
      double d3 = Double.POSITIVE_INFINITY;
      double d4 = Double.NEGATIVE_INFINITY;
      double d5 = Double.NEGATIVE_INFINITY;

      for (int i = 0; i < str.length(); ) {
         int n = str.codePointAt(i);
         i += Character.charCount(n);
         GlyphRenderData glyphRenderData;
         if ((glyphRenderData = this.getOrLoadGlyph(n, 0)).hasSize()) {
            list.add(new SizedGlyph(glyphRenderData, d));
            d2 = Math.min(d2, d + glyphRenderData.getAmount());
            d3 = Math.min(d3, this.baselineOffset + glyphRenderData.getAmount2());
            d4 = Math.max(d4, d + glyphRenderData.getAmount() + glyphRenderData.getAmount3());
            d5 = Math.max(d5, this.baselineOffset + glyphRenderData.getAmount2() + glyphRenderData.getAmount4());
         }

         d += glyphRenderData.getAmount5();
      }

      if (!Double.isFinite(d2)) {
         d5 = 0.0;
         d4 = 0.0;
         d3 = 0.0;
         d2 = 0.0;
      }

      return new TextLineRenderData(List.copyOf(list), d, d2, d3, d4, d5);
   }

   private boolean repackAtlas(int n) {
      NativeImage image = new NativeImage(Format.RGBA, n, n, false);
      image.fillRect(0, 0, n, n, 0);
      int n2 = this.atlasWidth;
      int n3 = this.atlasHeight;
      int n4 = this.atlasX;
      int n5 = this.atlasY;
      int n6 = this.atlasRowHeight;
      HashMap map = new HashMap<>(this.glyphAtlasPosMap2);
      this.glyphAtlasPosMap2.clear();
      this.atlasWidth = n;
      this.atlasHeight = n;
      this.atlasX = 0;
      this.atlasY = 0;
      this.atlasRowHeight = 0;

      for (Entry entry : this.glyphAtlasPosMap3.entrySet()) {
         if (!this.packGlyph((GlyphAtlasPos)entry.getKey(), (GlyphBitmap)entry.getValue(), image)) {
            image.close();
            this.glyphAtlasPosMap2.clear();
            this.glyphAtlasPosMap2.putAll(map);
            this.atlasWidth = n2;
            this.atlasHeight = n3;
            this.atlasX = n4;
            this.atlasY = n5;
            this.atlasRowHeight = n6;
            return false;
         }
      }

      this.textureResource.uploadImage(image);
      return true;
   }

   private PositionedTextLine layoutFormatted(FormattedCharSequence formattedCharSequence, double d, double d2, int n) {
      ArrayList list = new ArrayList();
      double[] doubles = new double[]{d};
      formattedCharSequence.accept((a, b, c) -> {
         if (c == 10) {
            doubles[0] = d;
            return true;
         }

         GlyphRenderData glyphRenderData;
         if ((glyphRenderData = this.getOrLoadGlyph(c, b)).hasSize()) {
            list.add(new PositionedGlyph(glyphRenderData, doubles[0], d2 + this.baselineOffset, this.resolveColor(n, b)));
         }

         doubles[0] += glyphRenderData.getAmount5();
         return true;
      });
      return new PositionedTextLine(list, doubles[0]);
   }

   private ScreenRectangle computeLineBounds(TextLineRenderData textLineRenderData, double d, double d2, boolean flag) {
      double d3 = d + textLineRenderData.getAmount2();
      double d4 = d2 + textLineRenderData.getAmount3();
      double d5 = d + textLineRenderData.getAmount4();
      double d6 = d2 + textLineRenderData.getAmount5();
      if (flag) {
         double d7 = Math.max(1.0, CustomFont.distance.getValue().floatValue());
         d3 -= d7;
         d4 -= d7;
         d5 += d7;
         d6 += d7;
      }

      return new ScreenRectangle(Mth.floor(d3), Mth.floor(d4), Mth.ceil(d5 - d3), Mth.ceil(d6 - d4)).transformMaxBounds(this.guiGraphics.pose());
   }

   @Override
   public void begin(GuiGraphics graphics) {
      if (this.isBuilding()) {
         throw new IllegalStateException("Already building");
      }

      this.guiGraphics = graphics;
      this.building = true;
      this.defaultShadowState = true;
   }

   private boolean packGlyph(GlyphAtlasPos glyphAtlasPos, GlyphBitmap glyphBitmap, NativeImage image) {
      if (!glyphBitmap.isValid()) {
         this.glyphAtlasPosMap2.put(glyphAtlasPos, new GlyphRenderData(0, 0, 0, 0, 0.0, 0.0, 0.0, 0.0, glyphBitmap.getAmount2()));
         return true;
      }

      if (image != null && glyphBitmap.getCount() <= this.atlasWidth && glyphBitmap.getCount2() <= this.atlasHeight) {
         int n = this.atlasX;
         int n2 = this.atlasY;
         int n3 = this.atlasRowHeight;
         if (n + glyphBitmap.getCount() > this.atlasWidth) {
            n = 0;
            n2 += n3;
            n3 = 0;
         }

         if (n2 + glyphBitmap.getCount2() > this.atlasHeight) {
            return false;
         }

         this.uploadGlyphBitmap(glyphBitmap, image, n, n2);
         this.glyphAtlasPosMap2.put(glyphAtlasPos, new GlyphRenderData(n, n2, glyphBitmap.getCount(), glyphBitmap.getCount2(), glyphBitmap.getO(), glyphBitmap.getAmount(), glyphBitmap.getCount() / 4.0, glyphBitmap.getCount2() / 4.0, glyphBitmap.getAmount2()));
         this.atlasX = n + glyphBitmap.getCount();
         this.atlasY = n2;
         this.atlasRowHeight = Math.max(n3, glyphBitmap.getCount2());
         return true;
      } else {
         return false;
      }
   }

   private void uploadGlyphBitmap(GlyphBitmap glyphBitmap, NativeImage image, int n, int n2) {
      BufferedImage image2 = glyphBitmap.getImage();

      int n3;
      int n4;
      for (n3 = 0; n3 < glyphBitmap.getCount2(); n3++) {
         for (n4 = 0; n4 < glyphBitmap.getCount(); ) {
            image.setPixel(n + n4, n2 + n3, image2.getRGB(n4++, n3));
         }
      }
   }

   private void submitLine(TextLineRenderData textLineRenderData, double d, double d2, int n, boolean flag) {
      if (this.textureResource.getDynamicTexture() != null) {
         ScreenRectangle screenRectangle = this.computeLineBounds(textLineRenderData, d, d2, flag);
         Matrix3x2f matrix3x2f = new Matrix3x2f(this.guiGraphics.pose());
         GpuSampler gpuSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
         TextureSetup textureSetup = TextureSetup.singleTexture(this.textureResource.getDynamicTexture().getTextureView(), gpuSampler);
         ScreenRectangle screenRectangle2;
         ScreenRectangle screenRectangle3 = (screenRectangle2 = ((IMixinGuiGraphics)this.guiGraphics).getScissorStack().peek()) != null ? screenRectangle2.intersection(screenRectangle) : screenRectangle;
         if (screenRectangle3 != null) {
            double d3 = Math.toRadians(CustomFont.direction.getValue().intValue());
            double d4 = CustomFont.distance.getValue().floatValue();
            double d5 = Math.cos(d3) * d4;
            double d6 = Math.sin(d3) * d4;
            int n2 = CustomFont.alpha.getValue() * (n >>> 24) / 255;
            ((IMixinGuiGraphics)this.guiGraphics)
               .getGuiRenderState()
               .submitGuiElement(
                  new TextRenderState(
                     RenderPipelines.GUI_TEXTURED,
                     textureSetup,
                     screenRectangle2,
                     screenRectangle3,
                     matrix3x2f,
                     textLineRenderData,
                     (float)d,
                     (float)(d2 + this.baselineOffset),
                     n,
                     flag,
                     (float)d5,
                     (float)d6,
                     n2 << 24,
                     this.atlasWidth,
                     this.atlasHeight
                  )
               );
         }
      }
   }

   private void updateFontMetrics() {
      this.fontHeight = Math.max(1.0, this.fontSize / 2.0);
      this.baselineOffset = this.fontHeight * 0.7777777777777778;
   }

   @Override
   public double drawString(PoseStack poseStack, String str, double d, double d2, int n, boolean flag) {
      if (str == null || str.isEmpty()) {
         return d;
      }

      if (!Language.getInstance().isDefaultRightToLeft() && str.indexOf(10) < 0 && str.indexOf(167) < 0) {
         this.checkBuilding();
         this.ensureGlyphsLoaded(str);
         TextLineRenderData textLineRenderData;
         if ((textLineRenderData = this.layoutLine(str)).getList().isEmpty()) {
            return d + textLineRenderData.getAmount();
         }

         this.submitLine(textLineRenderData, d, d2, this.ensureOpaqueAlpha(n), flag);
         return d + textLineRenderData.getAmount();
      } else {
         return this.drawString(poseStack, Language.getInstance().getVisualOrder(FormattedText.of(str)), d, d2, n, flag);
      }
   }

   private ScreenRectangle computeGlyphBounds(List<PositionedGlyph> list, boolean flag) {
      double d = Double.POSITIVE_INFINITY;
      double d2 = Double.POSITIVE_INFINITY;
      double d3 = Double.NEGATIVE_INFINITY;
      double d4 = Double.NEGATIVE_INFINITY;

      for (Iterator it = list.iterator(); it.hasNext(); ) {
         PositionedGlyph positionedGlyph = (PositionedGlyph)it.next();
         GlyphRenderData glyphRenderData = positionedGlyph.getGlyphRenderData();
         double d5 = positionedGlyph.getAmount() + glyphRenderData.getAmount();
         double d6 = positionedGlyph.getAmount2() + glyphRenderData.getAmount2();
         double d7 = d5 + glyphRenderData.getAmount3();
         double d8 = d6 + glyphRenderData.getAmount4();
         d = Math.min(d, d5);
         d2 = Math.min(d2, d6);
         d3 = Math.max(d3, d7);
         d4 = Math.max(d4, d8);
      }

      if (!Double.isFinite(d)) {
         return ScreenRectangle.empty();
      }

      if (flag) {
         double d9 = Math.max(1.0, CustomFont.distance.getValue().floatValue());
         d -= d9;
         d2 -= d9;
         d3 += d9;
         d4 += d9;
      }

      return new ScreenRectangle(Mth.floor(d), Mth.floor(d2), Mth.ceil(d3 - d), Mth.ceil(d4 - d2)).transformMaxBounds(this.guiGraphics.pose());
   }

   private GlyphAtlasPos resolveGlyphKey(int n, int n2) {
      int n3 = n;
      if (!this.font.canDisplay(n)) {
         n3 = 63;
      }

      return new GlyphAtlasPos(n3, n2);
   }

   private void ensureGlyphsLoaded(FormattedCharSequence formattedCharSequence) {
      ArrayList list = new ArrayList();
      HashSet set = new HashSet();
      formattedCharSequence.accept((a, b, c) -> {
         if (c == 10) {
            return true;
         }

         GlyphAtlasPos glyphAtlasPos = this.resolveGlyphKey(c, this.getStyleFlags(b));
         if (!this.glyphAtlasPosMap2.containsKey(glyphAtlasPos) && set.add(glyphAtlasPos)) {
            list.add(glyphAtlasPos);
         }

         return true;
      });
      if (!list.isEmpty()) {
         Iterator it = list.iterator();

         while (it.hasNext()) {
            GlyphAtlasPos glyphAtlasPos2 = (GlyphAtlasPos)it.next();
            this.loadGlyph(glyphAtlasPos2, false);
         }

         this.uploadAtlas();
      }
   }

   @Override
   public double drawWrappedText(PoseStack poseStack, FormattedText formattedText, double d, double d2, int n, boolean flag, double d3, double d4) {
      double d5 = 0.0;
      Iterator it = this.stringSplitter.splitLines(formattedText, Mth.ceil(d3), Style.EMPTY).iterator();

      while (it.hasNext()) {
         FormattedText formattedText2 = (FormattedText)it.next();
         this.drawString(poseStack, Language.getInstance().getVisualOrder(formattedText2), d, d2 + d5, n, flag);
         d5 += this.getFontHeight() + d4;
      }

      return d5;
   }

   @Override
   public double getStringWidth(String str) {
      return str != null && !str.isEmpty() && this.font != null ? this.stringSplitter.stringWidth(str) : 0.0;
   }

   public MinecraftFontRenderer() {
      this.glyphAtlasPosMap = new HashMap<>();
      this.glyphAtlasPosMap3 = new LinkedHashMap<>();
      this.integerMap = new HashMap<>();
      this.textureResource = new TextureResource();
      this.stringSplitter = new StringSplitter((a, b) -> (float)this.getCharWidth(a, b));
      this.building = false;
      this.defaultShadowState = true;
      this.fontSize = 18;
      this.fontHeight = 9.0;
      this.baselineOffset = 7.0;
      this.atlasWidth = 0;
      this.atlasHeight = 0;
      this.atlasX = 0;
      this.atlasY = 0;
      this.atlasRowHeight = 0;
   }

   @Override
   public double drawString(PoseStack poseStack, FormattedCharSequence formattedCharSequence, double d, double d2, int n, boolean flag) {
      this.checkBuilding();
      if (formattedCharSequence == null) {
         return d;
      } else {
         this.ensureGlyphsLoaded(formattedCharSequence);
         PositionedTextLine positionedTextLine;
         if ((positionedTextLine = this.layoutFormatted(formattedCharSequence, d, d2, this.ensureOpaqueAlpha(n))).getList().isEmpty()) {
            return positionedTextLine.getAmount();
         } else if (flag) {
            List list = this.createShadowGlyphs(positionedTextLine.getList());
            ArrayList list2;
            (list2 = new ArrayList(list.size() + positionedTextLine.getList().size())).addAll(list);
            list2.addAll(positionedTextLine.getList());
            this.submitGlyphs(list2, this.computeGlyphBounds(list2, true));
            return positionedTextLine.getAmount();
         } else {
            this.submitGlyphs(positionedTextLine.getList(), this.computeGlyphBounds(positionedTextLine.getList(), false));
            return positionedTextLine.getAmount();
         }
      }
   }

   @Override
   public double drawWrappedText(PoseStack poseStack, String str, double d, double d2, int n, boolean flag, double d3, double d4) {
      return this.drawWrappedText(poseStack, FormattedText.of(str), d, d2, n, flag, d3, d4);
   }

   public void setFont(FontFileEntry fontFileEntry2, int n) {
      if (fontFileEntry2 == null || !fontFileEntry2.equals(this.fontFileEntry) || n != this.fontSize) {
         this.resetAtlas();
         this.fontFileEntry = fontFileEntry2;
         this.fontSize = n;
         if (fontFileEntry2 != null) {
            this.font = fontFileEntry2.getFont();
            this.updateFontMetrics();
            this.initAtlas(512);
            this.preloadAsciiGlyphs();
            this.uploadAtlas();
         }
      }
   }

   private void ensureGlyphsLoaded(String str) {
      ArrayList list = new ArrayList();
      HashSet set = new HashSet();
      int n = 0;

      while (n < str.length()) {
         int n2 = str.codePointAt(n);
         n += Character.charCount(n2);
         GlyphAtlasPos glyphAtlasPos = this.resolveGlyphKey(n2, 0);
         if (!this.glyphAtlasPosMap2.containsKey(glyphAtlasPos) && set.add(glyphAtlasPos)) {
            list.add(glyphAtlasPos);
         }
      }

      if (!list.isEmpty()) {
         Iterator it = list.iterator();

         while (it.hasNext()) {
            GlyphAtlasPos glyphAtlasPos2 = (GlyphAtlasPos)it.next();
            this.loadGlyph(glyphAtlasPos2, false);
         }

         this.uploadAtlas();
      }
   }

   private void submitGlyphs(List<PositionedGlyph> list, ScreenRectangle screenRectangle) {
      if (!list.isEmpty() && this.textureResource.getDynamicTexture() != null) {
         Matrix3x2f matrix3x2f = new Matrix3x2f(this.guiGraphics.pose());
         GpuSampler gpuSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
         TextureSetup textureSetup = TextureSetup.singleTexture(this.textureResource.getDynamicTexture().getTextureView(), gpuSampler);
         ScreenRectangle screenRectangle2;
         ScreenRectangle screenRectangle3 = (screenRectangle2 = ((IMixinGuiGraphics)this.guiGraphics).getScissorStack().peek()) != null ? screenRectangle2.intersection(screenRectangle) : screenRectangle;
         if (screenRectangle3 != null) {
            ((IMixinGuiGraphics)this.guiGraphics)
               .getGuiRenderState()
               .submitGuiElement(new ShadowTextRenderState(RenderPipelines.GUI_TEXTURED, textureSetup, screenRectangle2, screenRectangle3, matrix3x2f, this.atlasWidth, this.atlasHeight, List.copyOf(list)));
         }
      }
   }

   private void initAtlas(int n) {
      NativeImage image;
      (image = new NativeImage(Format.RGBA, n, n, false)).fillRect(0, 0, n, n, 0);
      this.atlasHeight = this.atlasWidth = n;
      this.atlasX = 0;
      this.atlasY = 0;
      this.atlasRowHeight = 0;
      this.textureResource.uploadImage(image);
   }

   @Override
   public void popScissorBox() {
      this.checkBuilding();
      this.guiGraphics.disableScissor();
   }

   private void loadGlyph(GlyphAtlasPos glyphAtlasPos, boolean flag) {
      if (!this.glyphAtlasPosMap3.containsKey(glyphAtlasPos) && this.font != null) {
         GlyphBitmap glyphBitmap = this.rasterizeGlyph(glyphAtlasPos);
         this.glyphAtlasPosMap3.put(glyphAtlasPos, glyphBitmap);
         boolean flag2 = false;
         if (!this.packGlyph(glyphAtlasPos, glyphBitmap, this.getAtlasPixels())) {
            if (!this.growAtlas()) {
               this.glyphAtlasPosMap3.remove(glyphAtlasPos);
               this.glyphAtlasPosMap2.put(glyphAtlasPos, GlyphRenderData.glyphRenderData);
               return;
            }

            flag2 = true;
         }

         if (flag && !flag2) {
            this.uploadAtlas();
         }
      }
   }

   private int ensureOpaqueAlpha(int n) {
      return (n & -67108864) == 0 ? n | 0xFF000000 : n;
   }
}
