package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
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

public final class CustomSubmitNodeStorage extends SubmitNodeStorage {
   int outlineColor = 0;
   private final SubmitNodeStorage submitNodeStorage;

   @Override
   public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, CustomGeometryRenderer customGeometryRenderer) {
      super.order(0).submitCustomGeometry(poseStack, renderType, customGeometryRenderer);
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.submitCustomGeometry(poseStack, renderType, customGeometryRenderer);
      }
   }

   @Override
   public void submitBlock(PoseStack poseStack, BlockState state, int n, int n2, int n3) {
      super.order(0).submitBlock(poseStack, state, n, n2, this.outlineColor);
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.submitBlock(poseStack, state, n, n2, n3);
      }
   }

   @Override
   public void submitItem(
      PoseStack poseStack, ItemDisplayContext itemDisplayContext, int n, int n2, int n3, int[] ints, List<BakedQuad> list, RenderType renderType, FoilType foilType
   ) {
      SubmitNodeCollection submitNodeCollection = super.order(0);
      List list2 = list;
      submitNodeCollection.submitItem(poseStack, itemDisplayContext, n, n2, this.outlineColor, ints, list2, renderType, foilType);
      if (this.submitNodeStorage != null) {
         List list3 = list;
         this.submitNodeStorage.submitItem(poseStack, itemDisplayContext, n, n2, n3, ints, list3, renderType, foilType);
      }
   }

   @Override
   public SubmitNodeCollection order(int n) {
      return new CustomSubmitNodeCollection(this, super.order(n), this.submitNodeStorage != null ? this.submitNodeStorage.order(n) : null);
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
      super.order(0).submitModelPart(modelPart, poseStack, renderType, n, n2, textureAtlasSprite, flag, flag2, n3, null, this.outlineColor);
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.submitModelPart(modelPart, poseStack, renderType, n, n2, textureAtlasSprite, flag, flag2, n3, crumblingOverlay, n4);
      }
   }

   public void setOutlineColor(int n) {
      this.outlineColor = n;
   }

   @Override
   public void submitFlame(PoseStack poseStack, EntityRenderState entityRenderState, Quaternionf quaternionf) {
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.submitFlame(poseStack, entityRenderState, quaternionf);
      }
   }

   @Override
   public void submitParticleGroup(ParticleGroupRenderer particleGroupRenderer) {
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.submitParticleGroup(particleGroupRenderer);
      }
   }

   @Override
   public void submitText(
      PoseStack poseStack, float f, float f2, FormattedCharSequence formattedCharSequence, boolean flag, DisplayMode displayMode, int n, int n2, int n3, int n4
   ) {
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.submitText(poseStack, f, f2, formattedCharSequence, flag, displayMode, n, n2, n3, n4);
      }
   }

   @Override
   public void submitNameTag(PoseStack poseStack, @Nullable Vec3 vec, int n, Component component, boolean flag, int n2, double d, CameraRenderState cameraRenderState) {
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.submitNameTag(poseStack, vec, n, component, flag, n2, d, cameraRenderState);
      }
   }

   @Override
   public void clear() {
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.clear();
      }

      super.clear();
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
      super.order(0).submitModel(model, s, poseStack, renderType, n, n2, n3, textureAtlasSprite, this.outlineColor, null);
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.submitModel(model, s, poseStack, renderType, n, n2, n3, textureAtlasSprite, n4, crumblingOverlay);
      }
   }

   @Override
   public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockRenderState) {
      super.order(0).submitMovingBlock(poseStack, movingBlockRenderState);
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.submitMovingBlock(poseStack, movingBlockRenderState);
      }
   }

   @Override
   public void submitLeash(PoseStack poseStack, LeashState leashState) {
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.submitLeash(poseStack, leashState);
      }
   }

   @Override
   public void submitShadow(PoseStack poseStack, float f, List<ShadowPiece> list) {
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.submitShadow(poseStack, f, list);
      }
   }

   @Override
   public void submitBlockModel(PoseStack poseStack, RenderType renderType, BlockStateModel blockStateModel, float f, float f2, float f3, int n, int n2, int n3) {
      super.order(0).submitBlockModel(poseStack, renderType, blockStateModel, f, f2, f3, n, n2, this.outlineColor);
      if (this.submitNodeStorage != null) {
         this.submitNodeStorage.submitBlockModel(poseStack, renderType, blockStateModel, f, f2, f3, n, n2, n3);
      }
   }

   public CustomSubmitNodeStorage(SubmitNodeStorage submitNodeStorage2) {
      this.submitNodeStorage = submitNodeStorage2;
   }
}
