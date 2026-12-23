package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.IRenderer3D;

public final class Renderer3DImpl implements IRenderer3D {
   private boolean depthTest;
   private static final RenderType NO_DEPTH_TRIANGLES = RenderType.create(
      "rusherhack_debug_filled_box_no_depth_test",
      RenderSetup.builder(PipelineManager.DEBUG_FILLED_BOX_NO_DEPTH_TEST).sortOnUpload().setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup()
   );
   private PoseStack poseStack = null;
   private boolean building;
   public Matrix4f matrix4f;
   private static final RenderType renderType = RenderType.create(
      "rusherhack_debug_quads_no_depth_test", RenderSetup.builder(PipelineManager.DEBUG_QUADS_NO_DEPTH_TEST).sortOnUpload().createRenderSetup()
   );
   public static final RenderType renderType2 = RenderType.create(
      "rusherhack_lines_3d",
      RenderSetup.builder(PipelineManager.LINES_3D)
         .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
         .setOutputTarget(OutputTarget.MAIN_TARGET)
         .createRenderSetup()
   );
   private static final RenderType renderType3 = RenderType.create(
      "rusherhack_debug_filled_box",
      RenderSetup.builder(PipelineManager.DEBUG_FILLED_BOX).sortOnUpload().setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup()
   );
   public Matrix4f matrix4f2;
   private static final RenderType renderType4 = RenderType.create(
      "rusherhack_debug_quads", RenderSetup.builder(PipelineManager.DEBUG_QUADS).sortOnUpload().createRenderSetup()
   );
   private Matrix4f matrix4f3;
   public static final Renderer3DImpl renderer3DImpl = new Renderer3DImpl();
   private BufferSource bufferSource = null;
   private final CameraRenderState cameraRenderState = new CameraRenderState();
   public static final RenderType renderType5 = RenderType.create(
      "rusherhack_lines_3d_no_depth_test", RenderSetup.builder(PipelineManager.renderPipeline4).setOutputTarget(OutputTarget.MAIN_TARGET).createRenderSetup()
   );
   private Frustum frustum;

   private RenderType getQuadsRenderType() {
      return this.depthTest ? renderType4 : renderType;
   }

   public Renderer3DImpl() {
      this.building = false;
      this.depthTest = false;
   }

   @Override
   public void setDepthTest(boolean flag) {
      this.depthTest = flag;
   }

   public Frustum getFrustum() {
      return this.frustum;
   }

   public void setRenderMatrices(Camera camera, Matrix4f matrix4f4, Matrix4f matrix4f5, Matrix4f matrix4f6, Frustum frustum2) {
      this.frustum = frustum2;
      this.matrix4f2 = matrix4f5;
      this.matrix4f3 = matrix4f6;
      this.matrix4f = matrix4f4;
   }

   private RenderType getLinesRenderType() {
      return this.depthTest ? renderType2 : renderType5;
   }

   @Override
   public void drawLine(double d, double d2, double d3, double d4, double d5, double d6, float f, int n, int n2) {
      VertexConsumer consumer = this.bufferSource.getBuffer(this.getLinesRenderType());
      Pose pose = this.poseStack.last();
      float f2 = (float)(d - this.cameraRenderState.pos.x());
      float f3 = (float)(d2 - this.cameraRenderState.pos.y());
      float f4 = (float)(d3 - this.cameraRenderState.pos.z());
      float f5 = (float)(d4 - this.cameraRenderState.pos.x());
      float f6 = (float)(d5 - this.cameraRenderState.pos.y());
      float f7 = (float)(d6 - this.cameraRenderState.pos.z());
      this.emitGradientLine(consumer, pose, f2, f3, f4, n, f5, f6, f7, n2, f);
   }

   private void emitGradientLine(VertexConsumer consumer, Pose pose, float f, float f2, float f3, int n, float f4, float f5, float f6, int n2, float f7) {
      Vector3f vector3f = new Vector3f(f4 - f, f5 - f2, f6 - f3).normalize();
      consumer.addVertex(pose, f, f2, f3).setColor(n).setNormal(pose, vector3f).setLineWidth(f7);
      consumer.addVertex(pose, f4, f5, f6).setColor(n2).setNormal(pose, vector3f).setLineWidth(f7);
   }

   private void emitQuadDouble(
      VertexConsumer consumer,
      Pose pose,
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
   ) {
      this.addQuadVertex(
         consumer,
         pose,
         (float)d,
         (float)d2,
         (float)d3,
         n,
         (float)d4,
         (float)d5,
         (float)d6,
         n2,
         (float)d7,
         (float)d8,
         (float)d9,
         n3,
         (float)d10,
         (float)d11,
         (float)d12,
         n4
      );
   }

   @Override
   public void drawBox(BlockPos pos, double d, boolean flag, boolean flag2, float f, int n, int n2) {
      double x = pos.getX();
      double y = pos.getY();
      double z = pos.getZ();
      double d2 = 1.0;
      double d3 = 1.0;
      double d4 = 1.0;
      double d5 = x - d;
      double d6 = y - d;
      double d7 = z - d;
      double d8 = d2 + d * 2.0;
      double d9 = d3 + d * 2.0;
      double d10 = d4 + d * 2.0;
      this.drawBox(d5, d6, d7, d8, d9, d10, flag, flag2, f, n, n2);
   }

   @Override
   public void begin(PoseStack poseStack2, BufferSource bufferSource2, CameraRenderState cameraRenderState2) {
      if (this.building) {
         throw new IllegalStateException("Already building");
      }

      this.building = true;
      this.poseStack = poseStack2;
      this.bufferSource = bufferSource2;
      this.cameraRenderState.pos = cameraRenderState2.pos;
      this.cameraRenderState.blockPos = cameraRenderState2.blockPos;
      this.cameraRenderState.entityPos = cameraRenderState2.entityPos;
      this.cameraRenderState.orientation = cameraRenderState2.orientation;
      this.cameraRenderState.initialized = cameraRenderState2.initialized;
   }

   @Override
   public Vec2 projectToScreen(Vec3 vec) {
      Vec3 vec2 = Globals.mc.gameRenderer.getLevelRenderState().cameraRenderState.pos;
      Window window = Globals.mc.getWindow();
      int[] ints = new int[]{0, 0, 0, 0};
      ints[1] = 0;
      ints[2] = window.getWidth();
      ints[3] = window.getHeight();
      double d = vec.x - vec2.x;
      double d2 = vec.y - vec2.y;
      double d3 = vec.z - vec2.z;
      Vector4f vector4f = new Vector4f((float)d, (float)d2, (float)d3, 1.0F).mul(this.matrix4f);
      Matrix4f matrix4f4 = this.matrix4f2;
      float f = vector4f.x;
      float f2 = vector4f.y;
      float f3 = vector4f.z;
      Vector3f vector3f = new Vector3f();
      Vector3f vector3f2;
      return Math.abs((vector3f2 = matrix4f4.project(f, f2, f3, ints, vector3f)).z) > 1.0F
         ? null
         : new Vec2(vector3f2.x / window.getGuiScale(), (window.getHeight() - vector3f2.y) / window.getGuiScale());
   }

   private void emitLine(VertexConsumer consumer, Pose pose, float f, float f2, float f3, float f4, float f5, float f6, int n, float f7) {
      Vector3f vector3f = new Vector3f(f4 - f, f5 - f2, f6 - f3).normalize();
      consumer.addVertex(pose, f, f2, f3).setColor(n).setNormal(pose, vector3f).setLineWidth(f7);
      consumer.addVertex(pose, f4, f5, f6).setColor(n).setNormal(pose, vector3f).setLineWidth(f7);
   }

   private RenderType getFilledBoxRenderType() {
      return this.depthTest ? renderType3 : NO_DEPTH_TRIANGLES;
   }

   @Override
   public void end() {
      if (!this.building) {
         throw new IllegalStateException("Not building");
      }

      this.bufferSource.endBatch();
      this.building = false;
      this.poseStack = null;
      this.bufferSource = null;
      this.depthTest = false;
   }

   @Override
   public void drawQuad(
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
   ) {
      VertexConsumer consumer = this.bufferSource.getBuffer(this.getQuadsRenderType());
      Pose pose = this.poseStack.last();
      this.emitQuadDouble(
         consumer,
         pose,
         d - this.cameraRenderState.pos.x(),
         d2 - this.cameraRenderState.pos.y(),
         d3 - this.cameraRenderState.pos.z(),
         n,
         d4 - this.cameraRenderState.pos.x(),
         d5 - this.cameraRenderState.pos.y(),
         d6 - this.cameraRenderState.pos.z(),
         n2,
         d7 - this.cameraRenderState.pos.x(),
         d8 - this.cameraRenderState.pos.y(),
         d9 - this.cameraRenderState.pos.z(),
         n3,
         d10 - this.cameraRenderState.pos.x(),
         d11 - this.cameraRenderState.pos.y(),
         d12 - this.cameraRenderState.pos.z(),
         n4
      );
   }

   @Override
   public void drawShape(VoxelShape shape, double d, double d2, double d3, boolean flag, boolean flag2, float f, int n, int n2) {
      if (!shape.isEmpty()) {
         if (this.frustum.isVisible(shape.bounds().move(d, d2, d3))) {
            VoxelShape shape2 = shape.move(d - this.cameraRenderState.pos.x(), d2 - this.cameraRenderState.pos.y(), d3 - this.cameraRenderState.pos.z());
            Pose pose = this.poseStack.last();
            if (flag) {
               VertexConsumer consumer = this.bufferSource.getBuffer(this.getFilledBoxRenderType());
               shape2.forAllBoxes((a, b, c, d4, e, f2) -> {
                  float f3 = (float)(d4 - a);
                  float f6 = (float)(e - b);
                  float f4 = (float)(f2 - c);
                  this.emitFilledBox(consumer, pose, (float)a, (float)b, (float)c, f3, f6, f4, n);
               });
            }

            if (flag2) {
               VertexConsumer consumer2 = this.bufferSource.getBuffer(this.getLinesRenderType());
               shape2.forAllEdges(
                  (a2, b2, c2, d5, e2, f5) -> this.emitLine(
                     consumer2, pose, (float)a2, (float)b2, (float)c2, (float)d5, (float)e2, (float)f5, n2, f
                  )
               );
            }
         }
      }
   }

   private void addQuadVertex(
      VertexConsumer consumer,
      Pose pose,
      float f,
      float f2,
      float f3,
      int n,
      float f4,
      float f5,
      float f6,
      int n2,
      float f7,
      float f8,
      float f9,
      int n3,
      float f10,
      float f11,
      float f12,
      int n4
   ) {
      consumer.addVertex(pose, f, f2, f3).setColor(n);
      consumer.addVertex(pose, f4, f5, f6).setColor(n2);
      consumer.addVertex(pose, f7, f8, f9).setColor(n3);
      consumer.addVertex(pose, f10, f11, f12).setColor(n4);
   }

   private void emitFilledBox(VertexConsumer consumer, Pose pose, double d, double d2, double d3, double d4, double d5, double d6, int n) {
      float f = (float)d;
      float f2 = (float)d2;
      float f3 = (float)d3;
      float f4 = (float)(f + d4);
      float f5 = (float)(f2 + d5);
      float f6 = (float)(f3 + d6);
      this.addQuadVertex(consumer, pose, f4, f2, f3, n, f4, f5, f3, n, f4, f5, f6, n, f4, f2, f6, n);
      this.addQuadVertex(consumer, pose, f, f2, f3, n, f, f2, f6, n, f, f5, f6, n, f, f5, f3, n);
      this.addQuadVertex(consumer, pose, f, f2, f3, n, f, f5, f3, n, f4, f5, f3, n, f4, f2, f3, n);
      this.addQuadVertex(consumer, pose, f4, f2, f6, n, f4, f5, f6, n, f, f5, f6, n, f, f2, f6, n);
      this.addQuadVertex(consumer, pose, f, f5, f3, n, f, f5, f6, n, f4, f5, f6, n, f4, f5, f3, n);
      this.addQuadVertex(consumer, pose, f, f2, f3, n, f4, f2, f3, n, f4, f2, f6, n, f, f2, f6, n);
   }

   @Override
   public void drawBox(
      double d, double d2, double d3, double d4, double d5, double d6, boolean flag, boolean flag2, float f, int n, int n2
   ) {
      AABB box = new AABB(d, d2, d3, d + d4, d2 + d5, d3 + d6);
      if (this.frustum.isVisible(box)) {
         Pose pose = this.poseStack.last();
         double d7 = d - this.cameraRenderState.pos.x();
         double d8 = d2 - this.cameraRenderState.pos.y();
         double d9 = d3 - this.cameraRenderState.pos.z();
         if (flag) {
            this.emitFilledBox(this.bufferSource.getBuffer(this.getFilledBoxRenderType()), pose, d7, d8, d9, d4, d5, d6, n);
         }

         if (flag2) {
            this.emitBoxOutline(this.bufferSource.getBuffer(this.getLinesRenderType()), pose, d7, d8, d9, d4, d5, d6, f, n2);
         }
      }
   }

   private void emitBoxOutline(VertexConsumer consumer, Pose pose, double d, double d2, double d3, double d4, double d5, double d6, float f, int n) {
      this.emitLine(consumer, pose, (float)d, (float)d2, (float)d3, (float)(d + d4), (float)d2, (float)d3, n, f);
      this.emitLine(consumer, pose, (float)(d + d4), (float)d2, (float)d3, (float)(d + d4), (float)d2, (float)(d3 + d6), n, f);
      this.emitLine(consumer, pose, (float)(d + d4), (float)d2, (float)(d3 + d6), (float)d, (float)d2, (float)(d3 + d6), n, f);
      this.emitLine(consumer, pose, (float)d, (float)d2, (float)(d3 + d6), (float)d, (float)d2, (float)d3, n, f);
      this.emitLine(consumer, pose, (float)d, (float)(d2 + d5), (float)d3, (float)(d + d4), (float)(d2 + d5), (float)d3, n, f);
      this.emitLine(
         consumer, pose, (float)(d + d4), (float)(d2 + d5), (float)d3, (float)(d + d4), (float)(d2 + d5), (float)(d3 + d6), n, f
      );
      this.emitLine(
         consumer,
         pose,
         (float)(d + d4),
         (float)(d2 + d5),
         (float)(d3 + d6),
         (float)d,
         (float)(d2 + d5),
         (float)(d3 + d6),
         n,
         f
      );
      this.emitLine(consumer, pose, (float)d, (float)(d2 + d5), (float)(d3 + d6), (float)d, (float)(d2 + d5), (float)d3, n, f);
      this.emitLine(consumer, pose, (float)d, (float)d2, (float)d3, (float)d, (float)(d2 + d5), (float)d3, n, f);
      this.emitLine(consumer, pose, (float)(d + d4), (float)d2, (float)d3, (float)(d + d4), (float)(d2 + d5), (float)d3, n, f);
      this.emitLine(
         consumer, pose, (float)(d + d4), (float)d2, (float)(d3 + d6), (float)(d + d4), (float)(d2 + d5), (float)(d3 + d6), n, f
      );
      this.emitLine(consumer, pose, (float)d, (float)d2, (float)(d3 + d6), (float)d, (float)(d2 + d5), (float)(d3 + d6), n, f);
   }

   @Override
   public boolean isBuilding() {
      return this.building;
   }
}
