package org.rusherhack.client.api.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.utils.EntityUtils;
import org.rusherhack.core.utils.ColorUtils;

public interface IRenderer3D {
   default void drawBox(BlockPos pos, boolean flag, boolean flag2, int n, int n2) {
      this.drawBox(pos, 0.0, flag, flag2, n, n2);
   }

   default void drawShape(VoxelShape shape, double d, double d2, double d3, boolean flag, boolean flag2, int n) {
      this.drawShape(shape, d, d2, d3, flag, flag2, n, ColorUtils.transparency(n, 1.0F));
   }

   default void drawBox(double d, double d2, double d3, double d4, double d5, double d6, boolean flag, boolean flag2, int n, int n2) {
      this.drawBox(d, d2, d3, d4, d5, d6, flag, flag2, 1.0F, n, n2);
   }

   default void drawPlane(double d, double d2, double d3, double d4, double d5, Direction dir, boolean flag, boolean flag2, int n, int n2) {
      switch (IRenderer3D$1.$SwitchMap$net$minecraft$core$Direction[dir.ordinal()]) {
         case 1:
         case 2:
            this.drawBox(d, d2, d3, d4, 0.01, d5, flag, flag2, n, n2);
            return;
         case 3:
            this.drawBox(d, d2, d3, d4, d5, 0.01, flag, flag2, n, n2);
            return;
         case 4:
            this.drawBox(d, d2, d3 + d5, d4, d5, 0.01, flag, flag2, n, n2);
            return;
         case 5:
            this.drawBox(d, d2, d3, 0.01, d5, d4, flag, flag2, n, n2);
            return;
         case 6:
            this.drawBox(d + d5, d2, d3, 0.01, d5, d4, flag, flag2, n, n2);
      }
   }

   Vec2 projectToScreen(Vec3 vec);

   default void drawQuad(
      double d,
      double d2,
      double d3,
      double d4,
      double d5,
      double d6,
      double d7,
      double d8,
      double d9,
      double d10,
      double d11,
      double d12,
      int n
   ) {
      this.drawQuad(d, d2, d3, n, d4, d5, d6, n, d7, d8, d9, n, d10, d11, d12, n);
   }

   default void drawBox(Entity entity, float f, boolean flag, boolean flag2, int n) {
      this.drawBox(entity, f, flag, flag2, n, ColorUtils.transparency(n, 1.0F));
   }

   default void drawLine(Vec3 vec, Vec3 vec2, int n) {
      this.drawLine(vec.x, vec.y, vec.z, vec2.x, vec2.y, vec2.z, n);
   }

   void begin(PoseStack poseStack, BufferSource bufferSource, CameraRenderState cameraRenderState);

   default void drawBox(double d, double d2, double d3, double d4, double d5, double d6, DrawMode drawMode) {
      this.drawBox(d, d2, d3, d4, d5, d6, drawMode.fill(), drawMode.outline(), drawMode.fillColor(), drawMode.outlineColor());
   }

   default void drawBox(BlockPos pos, boolean flag, boolean flag2, int n) {
      this.drawBox(pos, flag, flag2, n, ColorUtils.transparency(n, 1.0F));
   }

   void drawShape(VoxelShape shape, double d, double d2, double d3, boolean flag, boolean flag2, float f, int n, int n2);

   default void drawQuad(Vec3 vec, Vec3 vec2, Vec3 vec3, Vec3 vec4, int n) {
      this.drawQuad(vec.x, vec.y, vec.z, vec2.x, vec2.y, vec2.z, vec3.x, vec3.y, vec3.z, vec4.x, vec4.y, vec4.z, n);
   }

   void drawBox(double d, double d2, double d3, double d4, double d5, double d6, boolean flag, boolean flag2, float f, int n, int n2);

   default void drawLine(Vec3 vec, Vec3 vec2, float f, int n) {
      this.drawLine(vec.x, vec.y, vec.z, vec2.x, vec2.y, vec2.z, f, n);
   }

   default void drawBox(Entity entity, float f, boolean flag, boolean flag2, int n, int n2) {
      AABB box = entity.getBoundingBox().move(-entity.getX(), -entity.getY(), -entity.getZ());
      double[] doubles = EntityUtils.interpolateEntityPosition(entity, f);
      double d = doubles[0] + box.minX;
      this.drawBox(d, doubles[1] + box.minY, doubles[2] + box.minZ, box.getXsize(), box.getYsize(), box.getZsize(), flag, flag2, n, n2);
   }

   default void begin(PoseStack poseStack, BufferSource bufferSource) {
      this.begin(poseStack, bufferSource, Globals.mc.gameRenderer.getLevelRenderState().cameraRenderState);
   }

   default void drawBox(Entity entity, float f, DrawMode drawMode) {
      this.drawBox(entity, f, drawMode.fill(), drawMode.outline(), drawMode.fillColor(), drawMode.outlineColor());
   }

   default void drawBox(BlockPos pos, DrawMode drawMode) {
      this.drawBox(pos, drawMode.fill(), drawMode.outline(), drawMode.fillColor(), drawMode.outlineColor());
   }

   default void drawShape(VoxelShape shape, double d, double d2, double d3, DrawMode drawMode) {
      this.drawShape(shape, d, d2, d3, drawMode.fill(), drawMode.outline(), drawMode.fillColor(), drawMode.outlineColor());
   }

   @Deprecated
   default void setLineWidth(float f) {
   }

   default void drawBox(double d, double d2, double d3, double d4, double d5, double d6, boolean flag, boolean flag2, int n) {
      this.drawBox(d, d2, d3, d4, d5, d6, flag, flag2, n, ColorUtils.transparency(n, 1.0F));
   }

   boolean isBuilding();

   void drawQuad(
      double d,
      double d2,
      double d3,
      int n,
      double d4,
      double d5,
      double d6,
      int n2,
      double d7,
      double d8,
      double d9,
      int n3,
      double d10,
      double d11,
      double d12,
      int n4
   );

   default void begin(PoseStack poseStack) {
      this.begin(poseStack, Globals.mc.renderBuffers().bufferSource());
   }

   void setDepthTest(boolean flag);

   void drawLine(double d, double d2, double d3, double d4, double d5, double d6, float f, int n, int n2);

   default void drawShape(VoxelShape shape, double d, double d2, double d3, boolean flag, boolean flag2, int n, int n2) {
      this.drawShape(shape, d, d2, d3, flag, flag2, 1.0F, n, n2);
   }

   void drawBox(BlockPos pos, double d, boolean flag, boolean flag2, float f, int n, int n2);

   default void drawPlane(double d, double d2, double d3, double d4, double d5, Direction dir, DrawMode drawMode) {
      this.drawPlane(d, d2, d3, d4, d5, dir, drawMode.fill(), drawMode.outline(), drawMode.fillColor(), drawMode.outlineColor());
   }

   default void drawBox(BlockPos pos, double d, boolean flag, boolean flag2, int n, int n2) {
      this.drawBox(pos, d, flag, flag2, 1.0F, n, n2);
   }

   void end();

   default void drawLine(double d, double d2, double d3, double d4, double d5, double d6, float f, int n) {
      this.drawLine(d, d2, d3, d4, d5, d6, f, n, n);
   }

   default void drawLine(double d, double d2, double d3, double d4, double d5, double d6, int n) {
      this.drawLine(d, d2, d3, d4, d5, d6, 1.0F, n);
   }

   default void drawPlane(double d, double d2, double d3, double d4, double d5, Direction dir, boolean flag, boolean flag2, int n) {
      this.drawPlane(d, d2, d3, d4, d5, dir, flag, flag2, n, ColorUtils.transparency(n, 1.0F));
   }
}
