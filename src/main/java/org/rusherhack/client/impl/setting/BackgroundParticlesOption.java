package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.gui.component.BackgroundParticle;
import org.rusherhack.client.impl.gui.component.BackgroundParticleNode;
import org.rusherhack.client.impl.util.enums.ParticlePhysicsMode;
import org.rusherhack.client.impl.module.movement.Velocity;

import com.mojang.blaze3d.platform.Window;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.util.Mth;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class BackgroundParticlesOption extends BackgroundOptionBase {
   public final BooleanSetting circles;
   public final NumberSetting<Integer> particles;
   public final NumberSetting<Float> velocity;
   public long lastUpdateTime;
   public final EnumSetting<ParticlePhysicsMode> mode = new EnumSetting<>("Mode", ParticlePhysicsMode.REPEL);
   private final List<BackgroundParticle> backgroundParticleList;
   public final NumberSetting<Float> maxLineDist;
   public final NumberSetting<Float> thickness;
   public final NumberSetting<Float> repelForce;
   public final NumberSetting<Float> repelRadius;
   public final ColorSetting color;
   public final NumberSetting<Float> bubbleExpansionFactor;
   public final NumberSetting<Float> bubbleDistanceExponent;
   public final NumberSetting<Float> radius;

   public BackgroundParticleNode toScreenPos(BackgroundParticleNode backgroundParticleNode) {
      Window window = Globals.mc.getWindow();
      return new BackgroundParticleNode(backgroundParticleNode.x % 1000.0, backgroundParticleNode.y % 1000.0).divide(1000.0).multiply(new BackgroundParticleNode(window.getGuiScaledWidth(), window.getGuiScaledHeight()));
   }

   @Override
   public void render(int n, int n2, RenderContext context, IRenderer2D renderer) {
      float f = 1.0F / this.maxLineDist.getValue();
      int n3 = 0;
      renderer.begin(context.graphics());

      for (int i = 0; n3 < this.particles.getValue(); n3 = ++i) {
         for (int j = i; j < this.particles.getValue(); j++) {
            BackgroundParticle backgroundParticle = this.backgroundParticleList.get(i);
            BackgroundParticle backgroundParticle2 = this.backgroundParticleList.get(j);
            BackgroundParticleNode backgroundParticleNode = this.toScreenPos(backgroundParticle.position);
            BackgroundParticleNode backgroundParticleNode2 = this.toScreenPos(backgroundParticle2.position);
            float f2;
            if (!((f2 = (float)backgroundParticleNode.distance(backgroundParticleNode2)) >= this.maxLineDist.getValue())) {
               float f3 = 1.0F - f2 * f;
               int n4 = ColorUtils.transparency(this.color.getValue(), (int)(f3 * 255.0F)).getRGB();
               renderer.drawLine(backgroundParticleNode.x, backgroundParticleNode.y, backgroundParticleNode2.x, backgroundParticleNode2.y, this.thickness.getValue(), n4);
            }
         }

         if (this.mode.getValue().equals(ParticlePhysicsMode.GRAB)) {
            BackgroundParticle backgroundParticle3 = this.backgroundParticleList.get(i);
            BackgroundParticleNode backgroundParticleNode3 = this.toScreenPos(backgroundParticle3.position);
            BackgroundParticleNode backgroundParticleNode4 = new BackgroundParticleNode(n, n2);
            float f4;
            if (!((f4 = (float)backgroundParticleNode3.distance(backgroundParticleNode4)) >= this.maxLineDist.getValue() + 100.0F)) {
               float f5 = 1.0F - f4 / (this.maxLineDist.getValue() + 100.0F);
               int n5 = ColorUtils.transparency(this.color.getValue(), (int)(f5 * 255.0F)).getRGB();
               renderer.drawLine(backgroundParticleNode3.x, backgroundParticleNode3.y, backgroundParticleNode4.x, backgroundParticleNode4.y, this.thickness.getValue(), n5);
            }
         }
      }

      if (this.mode.getValue().equals(ParticlePhysicsMode.GRAB) && (Boolean)this.circles.getValue()) {
         renderer.drawCircle(n, n2, this.radius.getValue().floatValue(), this.color.getValue().getRGB());
      }

      for (BackgroundParticle backgroundParticle4 : this.backgroundParticleList) {
         BackgroundParticleNode backgroundParticleNode5 = this.toScreenPos(backgroundParticle4.position);
         float value = this.radius.getValue();
         if (this.mode.getValue().equals(ParticlePhysicsMode.BUBBLE)) {
            double d = new BackgroundParticleNode(n, n2).distance(backgroundParticleNode5);
            double d2 = Math.pow(1.0 - d / 1000.0, this.bubbleDistanceExponent.getValue().floatValue()) * this.bubbleExpansionFactor.getValue().floatValue();
            value *= (float)Mth.clamp(d2, this.radius.getValue().floatValue(), d2);
         }

         if ((Boolean)this.circles.getValue()) {
            renderer.drawCircle(backgroundParticleNode5.x, backgroundParticleNode5.y, value, this.color.getValue().getRGB());
         }

         if (this.mode.getValue().equals(ParticlePhysicsMode.REPEL)) {
            backgroundParticle4.update(n, n2, context.partialTicks());
         } else {
            backgroundParticle4.updatePosition(this.lastUpdateTime, context.partialTicks());
         }
      }

      renderer.end();
      this.lastUpdateTime = System.currentTimeMillis();
   }

   private void initParticles() {
      this.backgroundParticleList.clear();
      Random random = new Random(System.nanoTime());

      for (int i = 0; i < this.particles.getValue(); ) {
         BackgroundParticleNode backgroundParticleNode = this.toScreenPos(new BackgroundParticleNode(random.nextFloat() * 1000.0F, random.nextFloat() * 1000.0F));
         BackgroundParticleNode backgroundParticleNode2 = new BackgroundParticleNode(random.nextFloat() * 2.0F - 1.0F, random.nextFloat() * 2.0F - 1.0F);
         List list = this.backgroundParticleList;
         BackgroundParticle backgroundParticle = new BackgroundParticle(this, backgroundParticleNode).setVelocity(backgroundParticleNode2);
         float value = this.velocity.getValue();
         i++;
         list.add(backgroundParticle.setTargetSpeed(value));
      }

      for (int j = 0; j < 100; j++) {
         Iterator it = this.backgroundParticleList.iterator();

         while (it.hasNext()) {
            BackgroundParticle backgroundParticle2 = (BackgroundParticle)it.next();
            backgroundParticle2.updatePosition(0L, 0.0F);
         }
      }
   }

   public BackgroundParticlesOption() {
      super("Particles");
      this.circles = new BooleanSetting("Circles", true);
      Integer n = 30;
      this.particles = new NumberSetting<>("Particles", n, 1, 250).onChange(a -> this.initParticles());
      this.radius = new NumberSetting<>("Radius", 2.0F, 0.0F, 5.0F).incremental(0.1);
      this.velocity = new NumberSetting<>("Velocity", 8.0F, 1.0F, 20.0F).incremental(0.1).onChange(a2 -> this.initParticles());
      this.thickness = new NumberSetting<>("Thickness", 1.0F, 0.0F, 3.0F).incremental(0.1);
      this.maxLineDist = new NumberSetting<>("MaxLineDist", 150.0F, 10.0F, 300.0F).incremental(0.1);
      this.repelRadius = new NumberSetting<>("RepelRadius", 100.0F, 10.0F, 300.0F).incremental(0.1).setVisibility(() -> this.mode.getValue().equals(ParticlePhysicsMode.REPEL));
      this.repelForce = new NumberSetting<>("RepelForce", 2.0F, 0.0F, 5.0F).incremental(0.1).setVisibility(() -> this.mode.getValue().equals(ParticlePhysicsMode.REPEL));
      this.bubbleExpansionFactor = new NumberSetting<>("BubbleExpansionFactor", 15.0F, 0.0F, 30.0F)
         .incremental(0.1)
         .setVisibility(() -> this.mode.getValue().equals(ParticlePhysicsMode.BUBBLE));
      this.bubbleDistanceExponent = new NumberSetting<>("BubbleDistanceExponent", 7.0F, 0.0F, 30.0F)
         .incremental(0.1)
         .setVisibility(() -> this.mode.getValue().equals(ParticlePhysicsMode.BUBBLE));
      this.color = new ColorSetting("Color", Color.WHITE).setAlphaAllowed(false);
      this.lastUpdateTime = System.currentTimeMillis();
      this.backgroundParticleList = new ArrayList<>();
      Setting[] settings = new Setting[]{this.mode, null, null, null, null, null, null, null, null, null, null, null};
      settings[1] = this.circles;
      settings[2] = this.particles;
      settings[3] = this.radius;
      settings[4] = this.velocity;
      settings[5] = this.thickness;
      settings[6] = this.maxLineDist;
      settings[7] = this.repelRadius;
      settings[8] = this.repelForce;
      settings[9] = this.bubbleExpansionFactor;
      settings[10] = this.bubbleDistanceExponent;
      settings[11] = this.color;
      this.registerSubSettings(settings);
      this.initParticles();
   }
}
