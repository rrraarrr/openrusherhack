package org.rusherhack.client.impl.gui.tooltip;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record PlayerViewRenderState(
   EntityRenderState entityRenderState,
   Vector3f vector3f,
   Quaternionf quaternionf,
   Quaternionf quaternionf2,
   int count,
   int count2,
   int count3,
   int count4,
   float value,
   ScreenRectangle rect,
   ScreenRectangle rect2
) implements PictureInPictureRenderState {
   public Quaternionf getQuaternionf2() {
      return this.quaternionf2;
   }

   public Vector3f getVector3f() {
      return this.vector3f;
   }

   @Override
   public ScreenRectangle bounds() {
      return this.rect2;
   }

   @Override
   public int y1() {
      return this.count4;
   }

   public PlayerViewRenderState(
      EntityRenderState entityRenderState2, Vector3f vector3f2, Quaternionf quaternionf3, Quaternionf quaternionf4, int n, int n2, int n3, int n4, float f, ScreenRectangle screenRectangle
   ) {
      this(entityRenderState2, vector3f2, quaternionf3, quaternionf4, n, n2, n3, n4, f, screenRectangle, PictureInPictureRenderState.getBounds(n, n2, n3, n4, screenRectangle));
   }

   public Quaternionf getQuaternionf() {
      return this.quaternionf;
   }

   @Override
   public int y0() {
      return this.count2;
   }

   @Override
   public int x1() {
      return this.count3;
   }

   @Override
   public int x0() {
      return this.count;
   }

   public EntityRenderState getEntityRenderState() {
      return this.entityRenderState;
   }

   @Override
   public float scale() {
      return this.value;
   }

   @Override
   public ScreenRectangle scissorArea() {
      return this.rect;
   }
}
