package org.rusherhack.client.impl.gui.tooltip;

import com.mojang.blaze3d.platform.Lighting.Entry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.CameraRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.rusherhack.client.api.Globals;

public final class PlayerViewPipRenderer extends PictureInPictureRenderer<PlayerViewRenderState> {
   private final EntityRenderDispatcher entityRenderDispatcher;

   @Override
   public String getTextureLabel() {
      return "playerview_entity";
   }

   @Override
   public Class<PlayerViewRenderState> getRenderStateClass() {
      return PlayerViewRenderState.class;
   }

   public PlayerViewPipRenderer(BufferSource bufferSource, EntityRenderDispatcher entityRenderDispatcher2) {
      super(bufferSource);
      this.entityRenderDispatcher = entityRenderDispatcher2;
   }

   public void renderPlayerView(PlayerViewRenderState playerViewRenderState, PoseStack poseStack) {
      Globals.mc.gameRenderer.getLighting().setupFor(Entry.ENTITY_IN_UI);
      Vector3f vector3f = playerViewRenderState.getVector3f();
      poseStack.translate(vector3f.x, vector3f.y, vector3f.z);
      poseStack.mulPose(playerViewRenderState.getQuaternionf());
      Quaternionf quaternionf = playerViewRenderState.getQuaternionf2();
      CameraRenderState cameraRenderState = new CameraRenderState();
      if (quaternionf != null) {
         cameraRenderState.orientation = quaternionf.conjugate(new Quaternionf()).rotateY((float) Math.PI);
      }

      FeatureRenderDispatcher featureRenderDispatcher;
      FeatureRenderDispatcher featureRenderDispatcher2 = featureRenderDispatcher = Globals.mc.gameRenderer.getFeatureRenderDispatcher();
      this.entityRenderDispatcher.submit(playerViewRenderState.getEntityRenderState(), cameraRenderState, 0.0, 0.0, 0.0, poseStack, featureRenderDispatcher.getSubmitNodeStorage());
      featureRenderDispatcher2.renderAllFeatures();
   }

   @Override
   public float getTranslateY(int n, int n2) {
      return n / 2.0F;
   }
   public void renderToTexture(org.rusherhack.client.impl.gui.tooltip.PlayerViewRenderState _a0, com.mojang.blaze3d.vertex.PoseStack _a1) { this.renderPlayerView(_a0, _a1); }
}
