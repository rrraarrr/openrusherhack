package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.ProjectilePredictor;
import org.rusherhack.client.PredictedPath;
import org.rusherhack.client.api.accessors.entity.IMixinAbstractArrow;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class Trajectories extends ToggleableModule {
   private final BooleanSetting prediction = new BooleanSetting("Prediction", true);
   private final BooleanSetting bowDraw = new BooleanSetting("BowDraw", false);
   private final BooleanSetting arrows = new BooleanSetting("Arrows", true);
   private final BooleanSetting airBorne = new BooleanSetting("AirBorne", true);
   private final BooleanSetting fireballs = new BooleanSetting("Fireballs", true);
   private final BooleanSetting fill = new BooleanSetting("Fill", true);
   private final BooleanSetting others = new BooleanSetting("Others", true);
   private final BooleanSetting pearls = new BooleanSetting("Pearls", true);
   private final NumberSetting<Integer> width;
   private final ColorSetting color = new ColorSetting("Color", ColorUtils.transparency(Color.CYAN, 64));
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final BooleanSetting target = new BooleanSetting("Target", true);
   private final BooleanSetting outline = new BooleanSetting("Outline", true);

   public Trajectories() {
      super("Trajectories", "Draws a line to where projectiles will land.", ModuleCategory.RENDER);
      CollapsibleSettingGroup collapsibleSettingGroup2 = new CollapsibleSettingGroup();
      this.collapsibleSettingGroup = collapsibleSettingGroup2.withPlayers(true, false, false, false, false).withHostiles(false);
      Integer n = 2;
      this.width = new NumberSetting<>("Width", n, 1, 5);
      this.airBorne.addSubSettings(this.arrows, this.fireballs, this.pearls);
      this.target.addSubSettings(this.fill, this.outline);
      this.others.addSubSettings(new Setting[]{this.collapsibleSettingGroup});
      this.registerSettings(this.prediction, this.others, this.airBorne, this.bowDraw, this.target, this.width, this.color);
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      IRenderer3D renderer = event.getRenderer();
      int n = this.color.getValue().getRGB();
      int n2 = ColorUtils.transparency(this.color.getValue().getRGB(), 1.0F);
      renderer.begin(event.getMatrixStack());
      renderer.setLineWidth(this.width.getValue().intValue());
      Iterator it = WorldUtils.getEntities().iterator();

      label85:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            Entity entity;
            if ((entity = (Entity)it.next()) instanceof Projectile) {
               Projectile projectile = (Projectile)entity;
               if (!(Boolean)this.airBorne.getValue()) {
                  it2 = it;
               } else if (!this.shouldRenderProjectile(projectile)) {
                  it2 = it;
               } else {
                  PredictedPath predictedPath;
                  if ((predictedPath = ProjectilePredictor.predictProjectile(projectile, 100)) != null) {
                     List list = predictedPath.getList();

                     for (int i = 0; i < list.size(); i++) {
                        Vec3 vec = (Vec3)list.get(i);
                        int size = list.size();
                        if (i == size - 1) {
                           renderer.drawLine(vec, vec.add(0.0, 0.1, 0.0), n2);
                        } else {
                           renderer.drawLine(vec, (Vec3)list.get(i + 1), n2);
                        }
                     }
                     continue label85;
                  }

                  it2 = it;
               }
            } else {
               if (!(entity instanceof LivingEntity living)) {
                  continue label85;
               }

               if (!(Boolean)this.prediction.getValue()) {
                  it2 = it;
               } else if (!(Boolean)this.others.getValue() && !(living instanceof LocalPlayer)) {
                  it2 = it;
               } else if ((Boolean)this.others.getValue() && !this.collapsibleSettingGroup.matches(living) && !(living instanceof LocalPlayer)) {
                  it2 = it;
               } else {
                  PredictedPath predictedPath2;
                  if ((predictedPath2 = ProjectilePredictor.predictHeldItem(living, (Boolean)this.bowDraw.getValue(), 150)) != null) {
                     List list2 = predictedPath2.getList();

                     for (int j = 0; j < list2.size(); j++) {
                        Vec3 vec2 = (Vec3)list2.get(j);
                        int size2 = list2.size();
                        if (j == size2 - 1) {
                           renderer.drawLine(vec2, vec2.add(0.0, 0.1, 0.0), n2);
                        } else {
                           renderer.drawLine(vec2, (Vec3)list2.get(j + 1), n2);
                        }
                     }

                     HitResult hit;
                     if ((hit = predictedPath2.getHitResult()) instanceof BlockHitResult) {
                        BlockHitResult hit2 = (BlockHitResult)hit;
                        if ((Boolean)this.target.getValue()) {
                           BlockPos pos = hit2.getBlockPos();
                           renderer.drawBox(pos, (Boolean)this.fill.getValue(), (Boolean)this.outline.getValue(), n);
                        }
                     }
                     continue label85;
                  }

                  it2 = it;
               }
            }
         }

         renderer.end();
         return;
      }
   }

   private boolean shouldRenderProjectile(Projectile projectile) {
      if (projectile instanceof Arrow arrow) {
         if ((Boolean)this.arrows.getValue() && !((IMixinAbstractArrow)arrow).rh_invokeIsInGround()) {
            return true;
         } else {
            return false;
         }
      } else if (projectile instanceof Fireball) {
         return (Boolean)this.fireballs.getValue();
      } else {
         return projectile instanceof ThrownEnderpearl ? (Boolean)this.pearls.getValue() : false;
      }
   }
}
