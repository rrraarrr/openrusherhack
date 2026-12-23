package org.rusherhack.client.impl.module.client;
import java.awt.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.BlockListSetting;
import org.rusherhack.client.impl.events.game.EventBlockAttack;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class DebugModule extends ToggleableModule {
   public static BlockPos blockPos;
   public static Vec3 vec3 = null;
   private final BlockListSetting blocks1 = new BlockListSetting("Blocks1", "configure blocks");

   public DebugModule() {
      super("Debug", ModuleCategory.CLIENT);
      this.registerSettings(new Setting[]{this.blocks1});
   }

   @Subscribe
   private void onBlockAttack(EventBlockAttack event) {
      blockPos = event.getBlockPos();
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if (Globals.mc.hitResult != null) {
         HitResult hit = Globals.mc.hitResult;
         if (Globals.mc.hitResult instanceof BlockHitResult) {
            BlockHitResult hit2 = (BlockHitResult)hit;
         }

         IRenderer3D renderer = event.getRenderer();
         Vec3 vec = Globals.mc.hitResult.getLocation();
         renderer.begin(event.getMatrixStack());
         int n = ColorUtils.transparency(Color.RED, 0.3F).getRGB();
         Vec3 vec2 = Globals.mc.player.position();
         Vec3 vec4 = vec2.add(1.0, 0.0, 0.0);
         Vec3 vec5 = vec2.add(1.0, 0.0, 1.0);
         Vec3 vec6 = vec2.add(0.0, 0.0, 1.0);
         renderer.drawQuad(vec2, vec4, vec5, vec6, n);
         renderer.end();
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
   }
}
