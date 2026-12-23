package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector.ParticleGroupRenderer;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState.LeashState;
import net.minecraft.client.renderer.entity.state.EntityRenderState.ShadowPiece;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

public final class CustomSubmitNodeCollection extends SubmitNodeCollection {
   public final CustomSubmitNodeStorage customSubmitNodeStorage;
   private final OrderedSubmitNodeCollector outlineCollector;
   private final OrderedSubmitNodeCollector delegateCollector;

   @Override
   public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, CustomGeometryRenderer customGeometryRenderer) {
      this.outlineCollector.submitCustomGeometry(poseStack, renderType, customGeometryRenderer);
      if (this.delegateCollector != null) {
         this.delegateCollector.submitCustomGeometry(poseStack, renderType, customGeometryRenderer);
      }
   }

   CustomSubmitNodeCollection(CustomSubmitNodeStorage customSubmitNodeStorage2, OrderedSubmitNodeCollector orderedSubmitNodeCollector, OrderedSubmitNodeCollector orderedSubmitNodeCollector2) {
      super(customSubmitNodeStorage2);
      this.customSubmitNodeStorage = customSubmitNodeStorage2;
      this.outlineCollector = orderedSubmitNodeCollector;
      this.delegateCollector = orderedSubmitNodeCollector2;
   }

   @Override
   public void submitText(
      PoseStack poseStack, float f, float f2, FormattedCharSequence formattedCharSequence, boolean flag, DisplayMode displayMode, int n, int n2, int n3, int n4
   ) {
      if (this.delegateCollector != null) {
         this.delegateCollector.submitText(poseStack, f, f2, formattedCharSequence, flag, displayMode, n, n2, n3, n4);
      }
   }

   @Override
   public void submitNameTag(PoseStack poseStack, @Nullable Vec3 vec, int n, Component component, boolean flag, int n2, double d, CameraRenderState cameraRenderState) {
      if (this.delegateCollector != null) {
         this.delegateCollector.submitNameTag(poseStack, vec, n, component, flag, n2, d, cameraRenderState);
      }
   }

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
      this.outlineCollector.submitModelPart(modelPart, poseStack, renderType, n, n2, textureAtlasSprite, flag, flag2, n3, null, this.customSubmitNodeStorage.outlineColor);
      if (this.delegateCollector != null) {
         this.delegateCollector.submitModelPart(modelPart, poseStack, renderType, n, n2, textureAtlasSprite, flag, flag2, n3, crumblingOverlay, n4);
      }
   }

   @Override
   public void submitFlame(PoseStack poseStack, EntityRenderState entityRenderState, Quaternionf quaternionf) {
      if (this.delegateCollector != null) {
         this.delegateCollector.submitFlame(poseStack, entityRenderState, quaternionf);
      }
   }

   @Override
   public void submitBlock(PoseStack poseStack, BlockState state, int n, int n2, int n3) {
      this.outlineCollector.submitBlock(poseStack, state, n, n2, this.customSubmitNodeStorage.outlineColor);
      if (this.delegateCollector != null) {
         this.delegateCollector.submitBlock(poseStack, state, n, n2, n3);
      }
   }

   @Override
   public void submitItem(
      PoseStack poseStack, ItemDisplayContext itemDisplayContext, int n, int n2, int n3, int[] ints, List<BakedQuad> list, RenderType renderType, FoilType foilType
   ) {
      List list2 = list;
      this.outlineCollector.submitItem(poseStack, itemDisplayContext, n, n2, this.customSubmitNodeStorage.outlineColor, ints, list2, renderType, foilType);
      if (this.delegateCollector != null) {
         List list3 = list;
         this.delegateCollector.submitItem(poseStack, itemDisplayContext, n, n2, n3, ints, list3, renderType, foilType);
      }
   }

   @Override
   public void submitShadow(PoseStack poseStack, float f, List<ShadowPiece> list) {
      if (this.delegateCollector != null) {
         this.delegateCollector.submitShadow(poseStack, f, list);
      }
   }

   @Override
   public void submitLeash(PoseStack poseStack, LeashState leashState) {
      if (this.delegateCollector != null) {
         this.delegateCollector.submitLeash(poseStack, leashState);
      }
   }

   @Override
   public void submitParticleGroup(ParticleGroupRenderer particleGroupRenderer) {
      if (this.delegateCollector != null) {
         this.delegateCollector.submitParticleGroup(particleGroupRenderer);
      }
   }

   @Override
   public void submitBlockModel(PoseStack poseStack, RenderType renderType, BlockStateModel blockStateModel, float f, float f2, float f3, int n, int n2, int n3) {
      this.outlineCollector.submitBlockModel(poseStack, renderType, blockStateModel, f, f2, f3, n, n2, this.customSubmitNodeStorage.outlineColor);
      if (this.delegateCollector != null) {
         this.delegateCollector.submitBlockModel(poseStack, renderType, blockStateModel, f, f2, f3, n, n2, n3);
      }
   }

   @Override
   public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockRenderState) {
      this.outlineCollector.submitMovingBlock(poseStack, movingBlockRenderState);
      if (this.delegateCollector != null) {
         this.delegateCollector.submitMovingBlock(poseStack, movingBlockRenderState);
      }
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
      this.outlineCollector.submitModel(model, s, poseStack, renderType, n, n2, n3, textureAtlasSprite, this.customSubmitNodeStorage.outlineColor, null);
      if (this.delegateCollector != null) {
         this.delegateCollector.submitModel(model, s, poseStack, renderType, n, n2, n3, textureAtlasSprite, n4, crumblingOverlay);
      }
   }
}
