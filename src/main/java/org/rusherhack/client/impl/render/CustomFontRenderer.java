package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.GlyphProvider.Conditional;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.GlyphStitcher;
import net.minecraft.client.gui.font.FontOption.Filter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.font.IFontRenderer;

public final class CustomFontRenderer implements IFontRenderer {
   private boolean defaultShadowState;
   public static final String CUSTOM_FONT_PREFIX = "rusherhack:custom_font/";
   public static final CustomFontRenderer DEFAULT = new CustomFontRenderer(Globals.mc.font);
   private boolean building;
   private int fontSize;
   private static int nextFontId = 0;
   private FontFileEntry fontFileEntry;
   private FontSet fontSet;
   private final Font font;
   private Font font2;
   public static final CustomFontRenderer ALT = new CustomFontRenderer(Globals.mc.font);
   private GlyphProvider glyphProvider;
   private GuiGraphics guiGraphics;

   @Override
   public boolean isBuilding() {
      return this.building;
   }

   @Override
   public void popScissorBox() {
   }

   @Override
   public void setDefaultShadowState(boolean flag) {
      this.defaultShadowState = flag;
   }

   public CustomFontRenderer(Font font3) {
      super();
      int n = 18;
      this.building = false;
      this.defaultShadowState = true;
      this.font2 = null;
      this.fontFileEntry = null;
      this.glyphProvider = null;
      this.fontSet = null;
      this.fontSize = n;
      this.font = font3;
   }

   @Override
   public boolean getDefaultShadowState() {
      return this.defaultShadowState;
   }

   @Override
   public void end() {
      if (!this.isBuilding()) {
         throw new IllegalStateException("Not building");
      }

      this.building = false;
      this.guiGraphics = null;
   }

   public void setFont(FontFileEntry fontFileEntry2, int n) {
      long l = 126617813105686L;
      if (fontFileEntry2 == null || !fontFileEntry2.equals(this.fontFileEntry) || n != this.fontSize) {
         this.closeFont();
         this.fontFileEntry = fontFileEntry2;
         this.fontSize = n;
         if (fontFileEntry2 == null) {
            this.font2 = null;
         } else {
            GlyphProvider glyphProvider2 = this.loadTrueTypeGlyphProvider(fontFileEntry2, n / 2.0F, 5.0F);
            long l2 = 4967842401623763205L ^ l;
            int n2 = nextFontId;
            nextFontId++;
            Identifier id = Identifier.fromNamespaceAndPath("rusherhack", "custom_font/" + n2);
            FontSet fontSet2 = new FontSet(new GlyphStitcher(Globals.mc.getTextureManager(), id));
            fontSet2.reload(List.of(new Conditional(glyphProvider2, Filter.ALWAYS_PASS)), Set.of());
            this.glyphProvider = glyphProvider2;
            this.fontSet = fontSet2;
            this.font2 = new Font(new FontSetProvider(fontSet2));
         }
      }
   }

   @Override
   public double getFontHeight() {
      return this.font2 != null ? this.fontSize / 2.0 : 9.0;
   }

   @Override
   public void scissorBox(double d, double d2, double d3, double d4) {
   }

   public Font getActiveFont() {
      return this.font2 == null ? this.font : this.font2;
   }

   @Override
   public double drawString(PoseStack poseStack, FormattedCharSequence formattedCharSequence, double d, double d2, int n, boolean flag) {
      Font font3 = this.getActiveFont();
      this.guiGraphics.drawString(font3, formattedCharSequence, (int)d, (int)d2, n, flag);
      return d + font3.width(formattedCharSequence);
   }

   @Override
   public double drawString(PoseStack poseStack, String str, double d, double d2, int n, boolean flag) {
      Font font3 = this.getActiveFont();
      this.guiGraphics.drawString(font3, str, (int)d, (int)d2, n, flag);
      return d + font3.width(str);
   }

   @Override
   public double drawWrappedText(PoseStack poseStack, FormattedText formattedText, double d, double d2, int n, boolean flag, double d3, double d4) {
      Font font3 = this.getActiveFont();
      double d5 = 0.0;
      Iterator it = font3.split(formattedText, (int)d3).iterator();

      while (it.hasNext()) {
         FormattedCharSequence formattedCharSequence = (FormattedCharSequence)it.next();
         this.guiGraphics.drawString(font3, formattedCharSequence, (int)d, (int)(d2 + d5), n, flag);
         d5 += this.getFontHeight() + d4;
      }

      return d5;
   }

   @Override
   public double getStringWidth(String str) {
      return this.getActiveFont().width(str);
   }

   private void closeFont() {
      if (this.fontSet != null) {
         this.fontSet.close();
         this.fontSet = null;
      }

      if (this.glyphProvider != null) {
         this.glyphProvider.close();
         this.glyphProvider = null;
      }

      this.fontFileEntry = null;
      this.font2 = null;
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

   private GlyphProvider loadTrueTypeGlyphProvider(FontFileEntry param1, float param2, float param3) {
org.lwjgl.util.freetype.FT_Face face = null;
java.nio.ByteBuffer buf = null;
try {
   try (java.io.InputStream is = java.nio.file.Files.newInputStream(param1.getPath())) {
      buf = com.mojang.blaze3d.platform.TextureUtil.readResource(is);
   }
   synchronized (net.minecraft.client.gui.font.providers.FreeTypeUtil.LIBRARY_LOCK) {
      try (org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush()) {
         org.lwjgl.PointerBuffer pp = stack.mallocPointer(1);
         net.minecraft.client.gui.font.providers.FreeTypeUtil.assertError(
            org.lwjgl.util.freetype.FreeType.FT_New_Memory_Face(net.minecraft.client.gui.font.providers.FreeTypeUtil.getLibrary(), buf, 0L, pp),
            "Initializing font face"
         );
         face = org.lwjgl.util.freetype.FT_Face.create(pp.get());
      }
      String fmt = org.lwjgl.util.freetype.FreeType.FT_Get_Font_Format(face);
      if (!"TrueType".equals(fmt)) {
         throw new java.io.IOException("Font is not in TTF format, was " + fmt);
      }
      net.minecraft.client.gui.font.providers.FreeTypeUtil.assertError(
         org.lwjgl.util.freetype.FreeType.FT_Select_Charmap(face, org.lwjgl.util.freetype.FreeType.FT_ENCODING_UNICODE),
         "Find unicode charmap"
      );
      return new com.mojang.blaze3d.font.TrueTypeGlyphProvider(buf, face, param2, param3, 0.0F, 0.0F, "");
   }
} catch (Exception e) {
   synchronized (net.minecraft.client.gui.font.providers.FreeTypeUtil.LIBRARY_LOCK) {
      if (face != null) {
         org.lwjgl.util.freetype.FreeType.FT_Done_Face(face);
      }
   }
   org.lwjgl.system.MemoryUtil.memFree(buf);
   if (e instanceof java.io.IOException ioe) {
      throw sneaky(ioe);
   }
   throw sneaky(new java.io.IOException("Failed to load font: " + param1.getName(), e));
}
   }

   @Override
   public double drawWrappedText(PoseStack poseStack, String str, double d, double d2, int n, boolean flag, double d3, double d4) {
      return this.drawWrappedText(poseStack, Component.literal(str), d, d2, n, flag, d3, d4);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException sneaky(Throwable t) throws E { throw (E)t; }
}
