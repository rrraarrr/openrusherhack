package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.rusherhack.client.api.accessors.render.IMixinRenderType;

public final class CustomOutlineBufferSource extends OutlineBufferSource {
   private final HashMap<RenderType, RenderType> renderTypeMap = new HashMap<>();
   private final BiFunction<Identifier, Boolean, RenderType> renderTypeFactory;

   public CustomOutlineBufferSource() {
      this(ChamsShaderManager.OUTLINE_RENDER_TYPE);
   }

   private RenderType getOutlineRenderType(RenderType renderType) {
      RenderType renderType2;
      if ((renderType2 = this.renderTypeMap.get(renderType)) != null) {
         return renderType2;
      } else {
         RenderType renderType3 = renderType.isOutline() ? renderType : renderType.outline().orElse(renderType);
         Optional opt;
         if ((opt = ((IMixinRenderType)renderType3)
               .getRenderSetup()
               .textures
               .values()
               .stream()
               .findFirst()
               .map(a -> this.renderTypeFactory.apply(a.location(), renderType3.pipeline().isCull())))
            .isPresent()) {
            RenderType renderType4 = (RenderType)opt.get();
            this.renderTypeMap.put(renderType, renderType4);
            return renderType4;
         } else {
            return null;
         }
      }
   }

   @Override
   public VertexConsumer getBuffer(RenderType renderType) {
      RenderType renderType2;
      if ((renderType2 = this.getOutlineRenderType(renderType)) != null) {
         VertexConsumer consumer = this.outlineBufferSource.getBuffer(renderType2);
         return new FixedLightVertexConsumer(consumer, super.outlineColor);
      } else {
         return new FixedLightVertexConsumer(null, this.outlineColor);
      }
   }

   public CustomOutlineBufferSource(BiFunction<Identifier, Boolean, RenderType> biFunction) {
      this.renderTypeFactory = biFunction;
   }
}
