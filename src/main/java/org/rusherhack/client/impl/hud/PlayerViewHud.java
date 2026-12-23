package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.gui.tooltip.PlayerViewPipRenderer;
import org.rusherhack.client.impl.gui.tooltip.PlayerViewRenderState;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.render.IMixinGameRenderer;
import org.rusherhack.client.api.accessors.render.IMixinGuiGraphics;
import org.rusherhack.client.api.accessors.render.IMixinGuiRenderer;
import org.rusherhack.client.api.feature.hud.ResizeableHudElement;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.utils.InputUtils;
import org.rusherhack.client.impl.events.game.EventEntityTurn;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.MathUtils;

public final class PlayerViewHud extends ResizeableHudElement {
   private final BooleanSetting forward;
   private double lookOffsetY;
   private double lookOffsetX;
   public static boolean renderingForward = false;

   public static void renderPart(GuiGraphics graphics, int n, int n2, int n3, int n4, int n5, float f, float f2, float f3, LivingEntity living) {
      float f4 = (n + n3) / 2.0F;
      float f5 = (n2 + n4) / 2.0F;
      float f6 = (float)Math.atan((f4 - f2) / 40.0F);
      float f7 = (float)Math.atan((f5 - f3) / 40.0F);
      Quaternionf quaternionf = new Quaternionf().rotateZ((float) Math.PI);
      Quaternionf quaternionf2 = new Quaternionf().rotateX(f7 * 20.0F * (float) (Math.PI / 180.0));
      quaternionf.mul(quaternionf2);
      EntityRenderState entityRenderState = Globals.mc.getEntityRenderDispatcher().getRenderer(living).createRenderState(living, 1.0F);
      entityRenderState.lightCoords = 15728880;
      entityRenderState.shadowPieces.clear();
      entityRenderState.outlineColor = 0;
      if (entityRenderState instanceof LivingEntityRenderState livingEntityRenderState) {
         livingEntityRenderState.bodyRot = 180.0F + f6 * 20.0F;
         livingEntityRenderState.yRot = f6 * 20.0F;
         LivingEntityRenderState livingEntityRenderState2;
         if (livingEntityRenderState.pose != Pose.FALL_FLYING) {
            livingEntityRenderState2 = livingEntityRenderState;
            livingEntityRenderState.xRot = -f7 * 20.0F;
         } else {
            livingEntityRenderState2 = livingEntityRenderState;
            livingEntityRenderState.xRot = 0.0F;
         }

         livingEntityRenderState2.boundingBoxWidth = livingEntityRenderState.boundingBoxWidth / livingEntityRenderState.scale;
         livingEntityRenderState.boundingBoxHeight = livingEntityRenderState.boundingBoxHeight / livingEntityRenderState.scale;
         livingEntityRenderState.scale = 1.0F;
      }

      Vector3f vector3f = new Vector3f(0.0F, entityRenderState.boundingBoxHeight / 2.0F + f, 0.0F);
      renderPart2(graphics, entityRenderState, n5, vector3f, quaternionf, quaternionf2, n - 50, n2 - 50, n3 + 50, n4 + 50);
   }

   @Subscribe
   private void onEntityTurn(EventEntityTurn event) {
      double d = event.getYRot() / 360.0;
      double d2 = event.getXRot() / 360.0;
      this.lookOffsetY = MathUtils.clamp(this.lookOffsetY + d2, -2.0, 2.0);
      this.lookOffsetX = MathUtils.clamp(this.lookOffsetX + d, -2.0, 2.0);
   }

   @Override
   public double getHeight() {
      return 70.0;
   }

   private static void renderPart2(
      GuiGraphics graphics, EntityRenderState entityRenderState, float f, Vector3f vector3f, Quaternionf quaternionf, Quaternionf quaternionf2, int n, int n2, int n3, int n4
   ) {
      ensurePipRenderer();
      IMixinGuiGraphics guiGraphics;
      (guiGraphics = (IMixinGuiGraphics)graphics)
         .getGuiRenderState()
         .submitPicturesInPictureState(new PlayerViewRenderState(entityRenderState, vector3f, quaternionf, quaternionf2, n, n2, n3, n4, f, guiGraphics.getScissorStack().peek()));
   }

   @Override
   public double getWidth() {
      return 50.0;
   }

   public PlayerViewHud() {
      super("PlayerView");

      this.forward = new BooleanSetting("Forward", false);
      this.lookOffsetX = 0.0;
      this.lookOffsetY = 0.0;
      this.setDescription("A smaller version of the player");
      this.registerSettings(new Setting[]{this.forward});
   }

   private static void ensurePipRenderer() {
      IMixinGuiRenderer guiRenderer;
      Map map;
      if (!(map = (guiRenderer = (IMixinGuiRenderer)((IMixinGameRenderer)Globals.mc.gameRenderer).getGuiRenderer()).getPictureInPictureRenderers())
         .containsKey(PlayerViewRenderState.class)) {
         HashMap map2;
         (map2 = new HashMap(map)).put(PlayerViewRenderState.class, new PlayerViewPipRenderer(guiRenderer.getBufferSource(), Globals.mc.getEntityRenderDispatcher()));
         guiRenderer.setPictureInPictureRenderers(map2);
      }
   }

   @Override
   public void renderContent(RenderContext context, double d, double d2) {
      double d3 = -InputUtils.getMouseX();
      double d4 = -InputUtils.getMouseY();
      double d5;
      double d6;
      if ((Boolean)this.forward.getValue()) {
         renderingForward = true;
         d5 = 0.0;
         d6 = 0.0;
      } else if (Globals.mc.screen != null) {
         d5 = d3 + (this.getStartX() + this.getScaledWidth() / 2.0);
         d6 = d4 + (this.getStartY() + this.getScaledHeight() / 2.0 - 20.0);
      } else {
         d5 = (int)(-(this.lookOffsetX * 100.0));
         d6 = (int)(-(this.lookOffsetY * 100.0));
      }

      float f = 0.0625F;
      if (Globals.mc.player.isFallFlying()) {
         f = 1.0F;
      }

      double d7 = this.getStartX();
      double d8 = this.getStartY();
      double d9 = d7 + this.getScaledWidth();
      double d10 = d8 + this.getScaledHeight();
      float f2 = (float)((d7 + d9) / 2.0 - d5);
      float f3 = (float)((d8 + d10) / 2.0 - d6);
      int n = Math.max(1, (int)Math.round(30.0 * this.getScale()));
      renderPart(
         context.graphics(),
         (int)Math.floor(d7),
         (int)Math.floor(d8),
         (int)Math.ceil(d9),
         (int)Math.ceil(d10),
         n,
         f,
         f2,
         f3,
         Globals.mc.player
      );
      renderingForward = false;
   }
}
