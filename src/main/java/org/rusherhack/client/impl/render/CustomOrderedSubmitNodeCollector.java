package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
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

public final class CustomOrderedSubmitNodeCollector implements OrderedSubmitNodeCollector {
   private final OrderedSubmitNodeCollector orderedSubmitNodeCollector;
   public final ItemSubmitNodeCollector itemSubmitNodeCollector;

   @Override
   public void submitBlockModel(PoseStack poseStack, RenderType renderType, BlockStateModel blockStateModel, float f, float f2, float f3, int n, int n2, int n3) {
      this.orderedSubmitNodeCollector.submitBlockModel(poseStack, renderType, blockStateModel, f, f2, f3, n, n2, n3);
   }

   @Override
   public void submitLeash(PoseStack poseStack, LeashState leashState) {
      this.orderedSubmitNodeCollector.submitLeash(poseStack, leashState);
   }

   @Override
   public void submitBlock(PoseStack poseStack, BlockState state, int n, int n2, int n3) {
      this.orderedSubmitNodeCollector.submitBlock(poseStack, state, n, n2, n3);
   }

   @Override
   public void submitFlame(PoseStack poseStack, EntityRenderState entityRenderState, Quaternionf quaternionf) {
      this.orderedSubmitNodeCollector.submitFlame(poseStack, entityRenderState, quaternionf);
   }

   @Override
   public void submitParticleGroup(ParticleGroupRenderer particleGroupRenderer) {
      this.orderedSubmitNodeCollector.submitParticleGroup(particleGroupRenderer);
   }

   @Override
   public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, CustomGeometryRenderer customGeometryRenderer) {
      RenderType renderType2;
      CustomGeometryRenderer customGeometryRenderer2;
      if (this.itemSubmitNodeCollector.solidMode) {
         renderType2 = this.itemSubmitNodeCollector.getSolidRenderType(renderType);
         customGeometryRenderer2 = customGeometryRenderer;
      } else {
         renderType2 = renderType;
         customGeometryRenderer2 = customGeometryRenderer;
      }

      this.orderedSubmitNodeCollector.submitCustomGeometry(poseStack, renderType2, customGeometryRenderer2);
   }

   @Override
   public void submitNameTag(PoseStack poseStack, @Nullable Vec3 vec, int n, Component component, boolean flag, int n2, double d, CameraRenderState cameraRenderState) {
      this.orderedSubmitNodeCollector.submitNameTag(poseStack, vec, n, component, flag, n2, d, cameraRenderState);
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
      this.itemSubmitNodeCollector.submitModelWrapped(this.orderedSubmitNodeCollector, model, s, poseStack, renderType, n, n2, n3, textureAtlasSprite, n4, crumblingOverlay);
   }

   @Override
   public void submitText(
      PoseStack poseStack, float f, float f2, FormattedCharSequence formattedCharSequence, boolean flag, DisplayMode displayMode, int n, int n2, int n3, int n4
   ) {
      this.orderedSubmitNodeCollector.submitText(poseStack, f, f2, formattedCharSequence, flag, displayMode, n, n2, n3, n4);
   }

   @Override
   public void submitShadow(PoseStack poseStack, float f, List<ShadowPiece> list) {
      this.orderedSubmitNodeCollector.submitShadow(poseStack, f, list);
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
      this.itemSubmitNodeCollector.submitModelPartWrapped(this.orderedSubmitNodeCollector, modelPart, poseStack, renderType, n, n2, textureAtlasSprite, flag, flag2, n3, crumblingOverlay, n4);
   }

   @Override
   public void submitItem(
      PoseStack poseStack, ItemDisplayContext itemDisplayContext, int n, int n2, int n3, int[] ints, List<BakedQuad> list, RenderType renderType, FoilType foilType
   ) {
      List list2 = list;
      this.itemSubmitNodeCollector.submitItemWrapped(this.orderedSubmitNodeCollector, poseStack, itemDisplayContext, n, n2, n3, ints, list2, renderType, foilType);
   }

   CustomOrderedSubmitNodeCollector(ItemSubmitNodeCollector itemSubmitNodeCollector2, OrderedSubmitNodeCollector orderedSubmitNodeCollector2) {
      this.itemSubmitNodeCollector = itemSubmitNodeCollector2;
      this.orderedSubmitNodeCollector = orderedSubmitNodeCollector2;
   }

   @Override
   public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockRenderState) {
      this.orderedSubmitNodeCollector.submitMovingBlock(poseStack, movingBlockRenderState);
   }
}
