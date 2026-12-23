package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.module.client.ColorsModule;
import org.rusherhack.client.impl.util.enums.ShaderRenderPattern;
import org.rusherhack.client.impl.util.switchmap.ViewModelSwitchMap;
import org.rusherhack.client.RusherHackClient;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.awt.Color;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.impl.events.game.render.EventRenderFirstPerson;
import org.rusherhack.client.impl.events.game.render.EventRenderArm;
import org.rusherhack.client.impl.render.ChamsShaderManager;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class ViewModel extends ToggleableModule {
   private final BooleanSetting shader = new BooleanSetting("Shader", "Use outline shader from ESP module", false);
   private final BooleanSetting sway = new BooleanSetting("Sway", "Toggle vanilla motion sway", true);
   private final NumberSetting<Integer> y = new NumberSetting<>("Y", 0, 0, 360);
   public final NumberSetting<Float> fOV = new NumberSetting<>("FOV", 75.0F, 10.0F, 150.0F).incremental(1.0);
   private final NumberSetting<Float> z = new NumberSetting<>("Z", 0.0F, -3.0F, 3.0F).incremental(0.1);
   private final NumberSetting<Float> x = new NumberSetting<>("X", 0.0F, -3.0F, 3.0F).incremental(0.1);
   private final NumberSetting<Float> y2 = new NumberSetting<>("Y", 1.0F, 0.0F, 2.0F).incremental(0.1);
   private final NumberSetting<Float> z2 = new NumberSetting<>("Z", 1.0F, 0.0F, 2.0F).incremental(0.1);
   private final BooleanSetting outline = new BooleanSetting("Outline", "Outline the object", true);
   private final EnumSetting<ShaderRenderPattern> filling = new EnumSetting<>("Filling", "How the inside of the object should be filled", ShaderRenderPattern.FLAT);
   private final BooleanSetting scale = new BooleanSetting("Scale", true);
   private final BooleanSetting whileEating = new BooleanSetting("WhileEating", false);
   private final NumberSetting<Integer> opacity = new NumberSetting<>("Opacity", 80, 0, 255);
   private final BooleanSetting fade = new BooleanSetting("Fade", "Fade the outline", true);
   private final NumberSetting<Float> x2 = new NumberSetting<>("X", 0.0F, -3.0F, 3.0F).incremental(0.1);
   private final NumberSetting<Integer> width;
   private final NumberSetting<Integer> x3 = new NumberSetting<>("X", 0, 0, 360);
   private final BooleanSetting shadow = new BooleanSetting("Shadow", "Toggle vanilla shadow", true);
   private final NumberSetting<Float> x4 = new NumberSetting<>("X", 1.0F, 0.0F, 2.0F).incremental(0.1);
   private final BooleanSetting offset = new BooleanSetting("Offset", true);
   private GpuBufferSlice gpuBufferSlice;
   private final NumberSetting<Integer> y3 = new NumberSetting<>("Y", 0, 0, 360);
   private final NumberSetting<Float> z3 = new NumberSetting<>("Z", 1.0F, 0.0F, 2.0F).incremental(0.1);
   public static ViewModel INSTANCE;
   private final BooleanSetting fill = new BooleanSetting("Fill", "Fill the inside of the object", true);
   private final NumberSetting<Float> y4 = new NumberSetting<>("Y", 0.0F, -3.0F, 3.0F).incremental(0.1);
   private final ChamsShaderManager chamsShaderManager;
   private final NumberSetting<Float> y5 = new NumberSetting<>("Y", 0.0F, -3.0F, 3.0F).incremental(0.1);
   private final GpuBuffer lightingBuffer;
   private final NumberSetting<Float> y6 = new NumberSetting<>("Y", 1.0F, 0.0F, 2.0F).incremental(0.1);
   private final BooleanSetting left = new BooleanSetting("Left", true);
   private final NumberSetting<Float> x5 = new NumberSetting<>("X", 1.0F, 0.0F, 2.0F).incremental(0.1);
   private final NumberSetting<Integer> z4 = new NumberSetting<>("Z", 0, 0, 360);
   private final BooleanSetting offset2 = new BooleanSetting("Offset", true);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final NumberSetting<Float> z5 = new NumberSetting<>("Z", 0.0F, -3.0F, 3.0F).incremental(0.1);
   private final BooleanSetting hands = new BooleanSetting("Hands", false);
   private final BooleanSetting whileEating2 = new BooleanSetting("WhileEating", false);
   private final NumberSetting<Integer> z6 = new NumberSetting<>("Z", 0, 0, 360);
   private final BooleanSetting rotate2 = new BooleanSetting("Rotate", true);
   private final NumberSetting<Integer> x6 = new NumberSetting<>("X", 0, 0, 360);
   private final BooleanSetting scale2 = new BooleanSetting("Scale", true);
   private final BooleanSetting right2 = new BooleanSetting("Right", true);
   private final BooleanSetting rainbowGradient;
   private final ColorSetting colorSetting;

   @Subscribe
   private void onRenderArm(EventRenderArm event) {
      InteractionHand hand = event.getHumanoidArm().equals(Globals.mc.player.getMainArm()) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
      Globals.mc.player.getItemInHand(hand);
      PoseStack poseStack = event.getPoseStack();
      if ((Boolean)this.hands.getValue() || !event.isEquipped()) {
         if (event.getHumanoidArm().equals(HumanoidArm.LEFT)) {
            if (!(Boolean)this.left.getValue()) {
               return;
            }

            if ((Boolean)this.offset2.getValue()
               && (
                  (Boolean)this.whileEating.getValue()
                     || !Globals.mc.player.isUsingItem()
                     || Globals.mc.player.getTicksUsingItem() <= 0
                     || !Globals.mc.player.getUsedItemHand().equals(hand)
               )) {
               poseStack.translate(this.x.getValue(), this.y4.getValue(), this.z5.getValue());
            }

            if ((Boolean)this.scale.getValue()) {
               poseStack.scale(this.x5.getValue(), this.y6.getValue(), this.z2.getValue());
            }

            if ((Boolean)this.rotate2.getValue()) {
               poseStack.mulPose(Axis.XP.rotationDegrees(this.x6.getValue().intValue()));
               poseStack.mulPose(Axis.YP.rotationDegrees(this.y3.getValue().intValue()));
               poseStack.mulPose(Axis.ZP.rotationDegrees(this.z4.getValue().intValue()));
               return;
            }
         } else if (event.getHumanoidArm().equals(HumanoidArm.RIGHT)) {
            if (!(Boolean)this.right2.getValue()) {
               return;
            }

            if ((Boolean)this.offset.getValue()
               && (
                  (Boolean)this.whileEating2.getValue()
                     || !Globals.mc.player.isUsingItem()
                     || Globals.mc.player.getTicksUsingItem() <= 0
                     || !Globals.mc.player.getUsedItemHand().equals(hand)
               )) {
               poseStack.translate(this.x2.getValue(), this.y5.getValue(), this.z.getValue());
            }

            if ((Boolean)this.scale2.getValue()) {
               poseStack.scale(this.x4.getValue(), this.y2.getValue(), this.z3.getValue());
            }

            if ((Boolean)this.rotate.getValue()) {
               poseStack.mulPose(Axis.XP.rotationDegrees(this.x3.getValue().intValue()));
               poseStack.mulPose(Axis.YP.rotationDegrees(this.y.getValue().intValue()));
               poseStack.mulPose(Axis.ZP.rotationDegrees(this.z6.getValue().intValue()));
            }
         }
      }
   }

   public ViewModel() {
      super("ViewModel", "Modify your viewmodel", ModuleCategory.RENDER);
      ColorSetting colorSetting2 = new ColorSetting("Color", "Color of the shader", Color.RED).setAlphaAllowed(false).setThemeSync(false);
      this.colorSetting = colorSetting2.setRainbow(true);
      this.rainbowGradient = new BooleanSetting("RainbowGradient", true).setVisibility(this.colorSetting::isRainbow);
      Integer n = 3;
      this.width = new NumberSetting<>("Width", n, 1, 50);
      this.chamsShaderManager = new ChamsShaderManager(true);
      INSTANCE = this;
      this.fill.addSubSettings(this.filling, this.opacity);
      this.outline.addSubSettings(this.width, this.fade);
      this.shader.addSubSettings(this.colorSetting, this.rainbowGradient, this.fill, this.outline);
      this.left.addSubSettings(this.scale, this.rotate2, this.offset2);
      this.scale.addSubSettings(this.x5, this.y6, this.z2);
      this.rotate2.addSubSettings(this.x6, this.y3, this.z4);
      this.offset2.addSubSettings(this.whileEating, this.x, this.y4, this.z5);
      this.right2.addSubSettings(this.scale2, this.rotate, this.offset);
      this.scale2.addSubSettings(this.x4, this.y2, this.z3);
      this.rotate.addSubSettings(this.x3, this.y, this.z6);
      this.offset.addSubSettings(this.whileEating2, this.x2, this.y5, this.z);
      this.registerSettings(this.shader, this.fOV, this.hands, this.sway, this.shadow, this.left, this.right2);
      int n2 = Mth.roundToward(Lighting.UBO_SIZE, RenderSystem.getDevice().getUniformOffsetAlignment());
      this.lightingBuffer = RenderSystem.getDevice().createBuffer(() -> "RH ViewModel Lighting UBO", 136, n2);
   }

   @Subscribe(stage = Stage.ALL)
   private void onRenderFirstPerson(EventRenderFirstPerson param1) {
switch (ViewModelSwitchMap.ints[param1.getStage().ordinal()]) {
   case 1 -> {
      if (this.shader.getValue()) {
         this.chamsShaderManager.updateUniforms(
            this.fill.getValue(),
            this.opacity.getValue() / 255.0F,
            this.filling.getValue().ordinal(),
            this.outline.getValue(),
            this.width.getValue(),
            this.fade.getValue(),
            this.colorSetting.isRainbow() && this.rainbowGradient.getValue(),
            ColorsModule.INSTANCE.saturation.getValue() / 100.0F,
            (System.currentTimeMillis() - RusherHackClient.START_TIME) / 1000.0F
         );
         this.chamsShaderManager.setColor(this.colorSetting.getValue().getRGB());
         param1.setSubmitNodeCollector(this.chamsShaderManager.getSubmitNodeStorage());
      }
      if (!this.shadow.getValue()) {
         this.gpuBufferSlice = RenderSystem.shaderLightDirections;
         float pitch = (float)Math.toRadians(Globals.mc.player.getXRot());
         float yaw = (float)Math.toRadians(Globals.mc.player.getYRot());
         org.joml.Vector3f dir = new org.joml.Vector3f(-Mth.sin(yaw) * Mth.cos(pitch), -Mth.sin(pitch), Mth.cos(yaw) * Mth.cos(pitch)).normalize();
         org.joml.Vector3f right = new org.joml.Vector3f(dir).cross(0.0F, 1.0F, 0.0F).normalize().mul(10000.0F);
         org.joml.Vector3f up = new org.joml.Vector3f(right).cross(dir).normalize().mul(10000.0F);
         try (org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush()) {
            java.nio.ByteBuffer buf = com.mojang.blaze3d.buffers.Std140Builder.onStack(stack, com.mojang.blaze3d.platform.Lighting.UBO_SIZE)
               .putVec3(right).putVec3(up).get();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.lightingBuffer.slice(), buf);
         } catch (Throwable t) {
            this.getLogger().error("Failed to update lighting buffer", new Object[]{t});
         }
         RenderSystem.setShaderLights(this.lightingBuffer.slice());
      }
      if (!this.sway.getValue()) {
         Globals.mc.player.xBobO = Globals.mc.player.xBob = Globals.mc.player.getXRot();
         Globals.mc.player.yBobO = Globals.mc.player.yBob = Globals.mc.player.getYRot();
      }
   }
   case 2 -> {
      if (!this.shadow.getValue()) {
         RenderSystem.setShaderLights(this.gpuBufferSlice);
      }
      if (this.shader.getValue()) {
         this.chamsShaderManager.renderOutline();
      }
   }
}
   }
}
