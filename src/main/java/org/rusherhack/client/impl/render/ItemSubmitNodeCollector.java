package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector.ParticleGroupRenderer;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState.LeashState;
import net.minecraft.client.renderer.entity.state.EntityRenderState.ShadowPiece;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup.TextureBinding;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.rusherhack.client.api.accessors.render.IMixinRenderType;
import org.rusherhack.mixin.MixinHelper;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class ItemSubmitNodeCollector implements SubmitNodeCollector {
   private final boolean forceGlint;
   private static final RenderType z = RenderType.create(
      "rusherhack_chams_entity_glint",
      RenderSetup.builder(PipelineManager.CHAMS_ENTITY_GLINT_THROUGH_WALLS)
         .withTexture("Sampler0", ItemRenderer.ENCHANTED_GLINT_ITEM)
         .setTextureTransform(TextureTransform.ENTITY_GLINT_TEXTURING)
         .createRenderSetup()
   );
   private final int solidColor;
   private final Map<RenderType, RenderType> renderTypeMap = new HashMap<>();
   final boolean solidMode;
   private final SubmitNodeCollector submitNodeCollector;

   @Override
   public void submitModelPart(
      ModelPart modelPart,
      PoseStack poseStack,
      RenderType renderType,
      int n,
      int n2,
      @Nullable TextureAtlasSprite textureAtlasSprite,
      boolean flag,
      boolean flag2,
      int n3,
      @Nullable CrumblingOverlay crumblingOverlay,
      int n4
   ) {
      if (this.submitNodeCollector != null) {
         this.submitModelPartWrapped(this.submitNodeCollector, modelPart, poseStack, renderType, n, n2, textureAtlasSprite, flag, flag2, n3, crumblingOverlay, n4);
      }
   }

   @Override
   public void submitBlock(PoseStack poseStack, BlockState state, int n, int n2, int n3) {
      if (this.submitNodeCollector != null) {
         this.submitNodeCollector.submitBlock(poseStack, state, n, n2, n3);
      }
   }

   <S> void submitModelWrapped(
      OrderedSubmitNodeCollector orderedSubmitNodeCollector,
      Model<? super S> model,
      S s,
      PoseStack poseStack,
      RenderType renderType,
      int n,
      int n2,
      int n3,
      @Nullable TextureAtlasSprite textureAtlasSprite,
      int n4,
      @Nullable CrumblingOverlay crumblingOverlay
   ) {
      if (this.solidMode) {
         orderedSubmitNodeCollector.submitModel(model, s, poseStack, this.getSolidRenderType(renderType), n, n2, this.solidColor, textureAtlasSprite, 0, null);
      } else {
         orderedSubmitNodeCollector.submitModel(model, s, poseStack, this.getThroughWallsRenderType(renderType), n, n2, n3, textureAtlasSprite, n4, crumblingOverlay);
         if (this.forceGlint && !this.isGlintRenderType(renderType)) {
            orderedSubmitNodeCollector.submitModel(model, s, poseStack, z, n, n2, -1, null, 0, null);
         }
      }
   }

   @Override
   public void submitBlockModel(PoseStack poseStack, RenderType renderType, BlockStateModel blockStateModel, float f, float f2, float f3, int n, int n2, int n3) {
      if (this.submitNodeCollector != null) {
         this.submitNodeCollector.submitBlockModel(poseStack, renderType, blockStateModel, f, f2, f3, n, n2, n3);
      }
   }

   @Override
   public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockRenderState) {
      if (this.submitNodeCollector != null) {
         this.submitNodeCollector.submitMovingBlock(poseStack, movingBlockRenderState);
      }
   }

   @Override
   public void submitParticleGroup(ParticleGroupRenderer particleGroupRenderer) {
      if (this.submitNodeCollector != null) {
         this.submitNodeCollector.submitParticleGroup(particleGroupRenderer);
      }
   }

   @Override
   public OrderedSubmitNodeCollector order(int n) {
      return new CustomOrderedSubmitNodeCollector(this, this.submitNodeCollector.order(n));
   }

   @Override
   public void submitFlame(PoseStack poseStack, EntityRenderState entityRenderState, Quaternionf quaternionf) {
      if (this.submitNodeCollector != null) {
         this.submitNodeCollector.submitFlame(poseStack, entityRenderState, quaternionf);
      }
   }

   @Override
   public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, CustomGeometryRenderer customGeometryRenderer) {
      if (this.submitNodeCollector != null) {
         RenderType renderType2;
         CustomGeometryRenderer customGeometryRenderer2;
         if (this.solidMode) {
            renderType2 = this.getSolidRenderType(renderType);
            customGeometryRenderer2 = customGeometryRenderer;
         } else {
            renderType2 = renderType;
            customGeometryRenderer2 = customGeometryRenderer;
         }

         this.submitNodeCollector.submitCustomGeometry(poseStack, renderType2, customGeometryRenderer2);
      }
   }

   void submitItemWrapped(
      OrderedSubmitNodeCollector orderedSubmitNodeCollector,
      PoseStack poseStack,
      ItemDisplayContext itemDisplayContext,
      int n,
      int n2,
      int n3,
      int[] ints,
      List<BakedQuad> list,
      RenderType renderType,
      FoilType foilType
   ) {
      if (this.solidMode) {
         int[] ints2 = this.recolorVertices(ints);
         RenderType renderType2 = this.getSolidRenderType(renderType);
         FoilType foilType2 = FoilType.NONE;
         List list2 = list;
         orderedSubmitNodeCollector.submitItem(poseStack, itemDisplayContext, n, n2, 0, ints2, list2, renderType2, foilType2);
      } else {
         RenderType renderType3 = this.getThroughWallsRenderType(renderType);
         FoilType foilType3 = FoilType.NONE;
         List list3 = list;
         orderedSubmitNodeCollector.submitItem(poseStack, itemDisplayContext, n, n2, n3, ints, list3, renderType3, foilType3);
         if ((foilType != FoilType.NONE || this.forceGlint) && !this.isGlintRenderType(renderType)) {
            FoilType foilType4 = FoilType.NONE;
            RenderType renderType4 = z;
            List list4 = list;
            orderedSubmitNodeCollector.submitItem(poseStack, itemDisplayContext, n, n2, 0, ints, list4, renderType4, foilType4);
         }
      }
   }

   private int[] recolorVertices(int[] ints) {
      int[] ints2 = (int[])ints.clone();

      for (int i = 0; i < ints2.length; ) {
         ints2[i++] = this.solidColor;
      }

      return ints2;
   }

   @Override
   public void submitNameTag(PoseStack poseStack, @Nullable Vec3 vec, int n, Component component, boolean flag, int n2, double d, CameraRenderState cameraRenderState) {
      if (this.submitNodeCollector != null) {
         CallbackInfo ci = new CallbackInfo("", true);
         Component component2 = MixinHelper.onRenderEntityNametag(MixinHelper.getCurrentRenderEntity(), component, poseStack, this.submitNodeCollector, n2, ci, -1);
         if (ci.isCancelled()) {
            return;
         }

         this.submitNodeCollector.submitNameTag(poseStack, vec, n, component2, flag, n2, d, cameraRenderState);
         Entity entity = MixinHelper.getCurrentRenderEntity();
         MixinHelper.onRenderEntityNametag(entity, component2, poseStack, this.submitNodeCollector, n2, ci, 1);
      }
   }

   RenderType getSolidRenderType(RenderType renderType) {
      return this.getThroughWallsRenderType(renderType);
   }

   private boolean isGlintRenderType(RenderType renderType) {
      return renderType.toString().toLowerCase(Locale.ROOT).contains("glint");
   }

   void submitModelPartWrapped(
      OrderedSubmitNodeCollector orderedSubmitNodeCollector,
      ModelPart modelPart,
      PoseStack poseStack,
      RenderType renderType,
      int n,
      int n2,
      @Nullable TextureAtlasSprite textureAtlasSprite,
      boolean flag,
      boolean flag2,
      int n3,
      @Nullable CrumblingOverlay crumblingOverlay,
      int n4
   ) {
      if (this.solidMode) {
         orderedSubmitNodeCollector.submitModelPart(modelPart, poseStack, this.getSolidRenderType(renderType), n, n2, textureAtlasSprite, flag, false, this.solidColor, null, 0);
      } else {
         orderedSubmitNodeCollector.submitModelPart(modelPart, poseStack, this.getThroughWallsRenderType(renderType), n, n2, textureAtlasSprite, flag, false, n3, crumblingOverlay, n4);
         if ((flag2 || this.forceGlint) && !this.isGlintRenderType(renderType)) {
            orderedSubmitNodeCollector.submitModelPart(modelPart, poseStack, z, n, n2, null, flag, false, -1, null, 0);
         }
      }
   }

   public ItemSubmitNodeCollector(SubmitNodeCollector submitNodeCollector2, boolean flag, int n, boolean flag2) {
      this.submitNodeCollector = submitNodeCollector2;
      this.solidMode = flag;
      this.solidColor = n;
      this.forceGlint = flag2;
   }

   @Override
   public void submitShadow(PoseStack poseStack, float f, List<ShadowPiece> list) {
      if (this.submitNodeCollector != null) {
         this.submitNodeCollector.submitShadow(poseStack, f, list);
      }
   }

   private RenderType getThroughWallsRenderType(RenderType renderType) {
      RenderSetup renderSetup = ((IMixinRenderType)renderType).getRenderSetup();
      System.out.println("Original RenderType: " + renderType);
      System.out.println("Textures: " + renderSetup.textures);
      return this.renderTypeMap
         .computeIfAbsent(
            renderType,
            a -> ((IMixinRenderType)a)
               .getRenderSetup()
               .textures
               .values()
               .stream()
               .findFirst()
               .map(TextureBinding::location)
               .map(
                  a2 -> RenderType.create(
                     "rusherhack_chams_entity_fill",
                     RenderSetup.builder(PipelineManager.CHAMS_ENTITY_TRANSLUCENT_THROUGH_WALLS).withTexture("Sampler0", a2).useLightmap().useOverlay().sortOnUpload().createRenderSetup()
                  )
               )
               .orElse(a)
         );
   }

   @Override
   public <S> void submitModel(
      Model<? super S> model,
      S s,
      PoseStack poseStack,
      RenderType renderType,
      int n,
      int n2,
      int n3,
      @Nullable TextureAtlasSprite textureAtlasSprite,
      int n4,
      @Nullable CrumblingOverlay crumblingOverlay
   ) {
      if (this.submitNodeCollector != null) {
         this.submitModelWrapped(this.submitNodeCollector, model, s, poseStack, renderType, n, n2, n3, textureAtlasSprite, n4, crumblingOverlay);
      }
   }

   @Override
   public void submitLeash(PoseStack poseStack, LeashState leashState) {
      if (this.submitNodeCollector != null) {
         this.submitNodeCollector.submitLeash(poseStack, leashState);
      }
   }

   @Override
   public void submitText(
      PoseStack poseStack, float f, float f2, FormattedCharSequence formattedCharSequence, boolean flag, DisplayMode displayMode, int n, int n2, int n3, int n4
   ) {
      if (this.submitNodeCollector != null) {
         this.submitNodeCollector.submitText(poseStack, f, f2, formattedCharSequence, flag, displayMode, n, n2, n3, n4);
      }
   }

   @Override
   public void submitItem(
      PoseStack poseStack, ItemDisplayContext itemDisplayContext, int n, int n2, int n3, int[] ints, List<BakedQuad> list, RenderType renderType, FoilType foilType
   ) {
      if (this.submitNodeCollector != null) {
         List list2 = list;
         this.submitItemWrapped(this.submitNodeCollector, poseStack, itemDisplayContext, n, n2, n3, ints, list2, renderType, foilType);
      }
   }
}
