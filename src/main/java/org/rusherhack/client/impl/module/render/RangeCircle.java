package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.module.client.ColorsModule;
import org.rusherhack.client.impl.util.enums.RangeCircleRenderMode;
import java.awt.Color;
import java.util.Iterator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.EntityUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class RangeCircle extends ToggleableModule {
   private final BooleanSetting others = new BooleanSetting("Others", false);
   private final NumberSetting<Float> thickness = new NumberSetting<>("Thickness", 2.0F, 1.0F, 5.0F);
   private final NumberSetting<Float> radius = new NumberSetting<>("Radius", 4.5F, 1.0F, 6.0F);
   private final NumberSetting<Float> radius2 = new NumberSetting<>("Radius", 4.5F, 1.0F, 6.0F);
   private final ColorSetting colorSetting;
   private final EnumSetting<RangeCircleRenderMode> rainbowMode;
   private final BooleanSetting morph = new BooleanSetting("Morph", true);
   private final EnumSetting<RangeCircleMode> mode = new EnumSetting<>("Mode", RangeCircleMode.OUTLINE);

   public RangeCircle() {
      super("RangeCircle", "Draws a circle at your feet indicating your hit range", ModuleCategory.RENDER);
      ColorSetting colorSetting2 = new ColorSetting("Color", Color.CYAN);
      this.colorSetting = colorSetting2.setRainbow(true);
      this.rainbowMode = new EnumSetting<>("RainbowMode", RangeCircleRenderMode.DYNAMIC).setVisibility(this.colorSetting::isRainbow);
      this.others.addSubSettings(new Setting[]{this.radius});
      Setting[] settings = new Setting[6];
      settings[0] = this.radius2;
      settings[1] = this.thickness;
      settings[2] = this.morph;
      settings[3] = this.others;
      settings[4] = this.colorSetting;
      settings[5] = this.rainbowMode;
      this.registerSettings(settings);
   }

   private void drawRangeCircle(Player player, float f2, float f3, IRenderer3D renderer) {
      Vec3 vec = EntityUtils.interpolateEntityVec(player, f3);
      int color = this.colorSetting.getValueRGB();
      double d = (double)System.currentTimeMillis() / (6.0F / ColorsModule.INSTANCE.speed.getValue());
      Vec3 vec2 = null;

      for (float f4 = 0.0F; f4 <= 720.0F; f4 += 0.5F) {
         if (this.colorSetting.isRainbow() && this.rainbowMode.getValue().equals(RangeCircleRenderMode.DYNAMIC)) {
            double d2;
            color = Color.HSBtoRGB(
               (float)(d = (d2 = d + 1.0) % 360.0) / 360.0F,
               ColorsModule.INSTANCE.saturation.getValue().intValue() / 100.0F,
               ColorsModule.INSTANCE.brightness.getValue().intValue() / 100.0F
            );
         }

         Vec3 vec3 = new Vec3(vec.x + Math.sin(f4 * Math.PI / 180.0) * f2, vec.y + 0.01, vec.z + Math.cos(f4 * Math.PI / 180.0) * f2);
         BlockHitResult hit;
         if ((Boolean)this.morph.getValue()
            && (hit = Globals.mc.level.clip(new ClipContext(new Vec3(vec.x, vec.y + 0.01, vec.z), vec3, Block.COLLIDER, Fluid.NONE, player))).getType()
               == Type.BLOCK) {
            vec3 = hit.getLocation();
         }

         if (vec2 != null) {
            renderer.drawLine(vec2, vec3, color);
         }

         vec2 = vec3;
      }
   }

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      IRenderer3D renderer = event.getRenderer();
      renderer.begin(event.getMatrixStack());
      renderer.setLineWidth(this.thickness.getValue());
      Iterator it = Globals.mc.level.players().iterator();

      while (it.hasNext()) {
         Player player;
         if (!(player = (Player)it.next()).equals(Globals.mc.player) && !(Boolean)this.others.getValue()) {
         } else {
            this.drawRangeCircle(player, player.equals(Globals.mc.player) ? this.radius2.getValue() : this.radius.getValue(), event.getPartialTicks(), renderer);
         }
      }

      renderer.end();
   }
}
