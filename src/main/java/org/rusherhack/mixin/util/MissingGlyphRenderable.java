package org.rusherhack.mixin.util;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.font.TextRenderable.Styled;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

public final class MissingGlyphRenderable implements Styled {
   private final float top;
   private final Style style;
   private static final Identifier identifier = MissingTextureAtlasSprite.getLocation();
   private static final RenderType renderType = RenderTypes.textSeeThrough(MissingGlyphRenderable.identifier);
   private static final RenderType renderType2 = RenderTypes.text(MissingGlyphRenderable.identifier);
   private final float left;
   private final float width;
   private static final RenderType renderType3 = RenderTypes.textPolygonOffset(identifier);
   private static int opaqueFlag;

   @Override
   public RenderPipeline guiPipeline() {
      return RenderPipelines.GUI_TEXT;
   }

   public MissingGlyphRenderable(float f, float f2, float f3, Style style2) {
      super();
      int n = getInverseOpaqueFlag();
      this.left = f;
      this.top = f2;
      this.width = f3;
      this.style = style2;
      if (n != 0) {
      }
   }

   @Override
   public Style style() {
      return this.style;
   }

   static {
      setOpaqueFlag(89);
   }

   @Override
   public float right() {
      return this.left + this.width;
   }

   @Override
   public float bottom() {
      return this.top + 9.0F;
   }

   @Override
   public float top() {
      return this.top;
   }

   @Override
   public void render(Matrix4f matrix4f, VertexConsumer consumer, int n, boolean flag) {
   }

   @Override
   public GpuTextureView textureView() {
      return Minecraft.getInstance().getTextureManager().getTexture(identifier).getTextureView();
   }

   @Override
   public float left() {
      return this.left;
   }

   @Override
   public RenderType renderType(DisplayMode displayMode) {
      switch (MissingGlyphProvider.ints[displayMode.ordinal()]) {
         case 1:
            return renderType2;
         case 2:
            return renderType;
         case 3:
            return renderType3;
         default:
            throw new MatchException(null, null);
      }
   }

   public static void setOpaqueFlag(int n) {
      opaqueFlag = n;
   }

   public static int getOpaqueFlag() {
      return opaqueFlag;
   }

   public static int getInverseOpaqueFlag() {
      int n = getOpaqueFlag();
      return n == 0 ? 35 : 0;
   }
}
